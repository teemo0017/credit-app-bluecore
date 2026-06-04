package com.bluecore.credit.service;

import com.bluecore.credit.dto.ChangeStatusRequest;
import com.bluecore.credit.dto.CreateCreditRequest;
import com.bluecore.credit.dto.CreditResponse;
import com.bluecore.credit.exception.BusinessException;
import com.bluecore.credit.exception.ResourceNotFoundException;
import com.bluecore.credit.model.Cliente;
import com.bluecore.credit.model.CreditApplication;
import com.bluecore.credit.model.CreditStatus;
import com.bluecore.credit.repository.ClienteRepository;
import com.bluecore.credit.repository.CreditApplicationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreditApplicationServiceTest {

    @Mock private CreditApplicationRepository repository;
    @Mock private ClienteRepository clienteRepository;

    @InjectMocks private CreditApplicationService service;

    // ── helpers ──────────────────────────────────────────────────────────────

    private Cliente cliente() {
        return Cliente.builder()
                .id(1L).nombre("Juan Perez").usuario("jperez")
                .correo("juan@test.com").identificacion("12345678")
                .sexo("M").edad(30).telefono("7000-0000")
                .contrasena("hash").build();
    }

    private CreateCreditRequest requestValido() {
        return new CreateCreditRequest(
                new BigDecimal("5000"), 24,
                new BigDecimal("2000"), "Compra de vehiculo");
    }

    private CreditApplication solicitudPendiente(Long id) {
        return CreditApplication.builder()
                .id(id).cliente(cliente())
                .monto(new BigDecimal("5000")).plazoMeses(24)
                .tasaInteres(new BigDecimal("18.00"))
                .cuotaMensual(new BigDecimal("249.62"))
                .ingresoMensual(new BigDecimal("2000"))
                .proposito("Compra de vehiculo")
                .estado(CreditStatus.PENDIENTE)
                .comentario("Solicitud pendiente de revision")
                .build();
    }

    // ── create ───────────────────────────────────────────────────────────────

    @Test
    void create_debeGuardarConEstadoPendienteYComentarioDefault() {
        when(clienteRepository.findByUsuario("jperez")).thenReturn(Optional.of(cliente()));
        when(repository.save(any())).thenAnswer(inv -> {
            CreditApplication a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        CreditResponse r = service.create(requestValido(), "jperez");

        assertThat(r.estado()).isEqualTo(CreditStatus.PENDIENTE);
        assertThat(r.monto()).isEqualByComparingTo("5000");
        assertThat(r.comentario()).isEqualTo("Solicitud pendiente de revision");
        assertThat(r.cuotaMensual()).isPositive();
    }

    @Test
    void create_debeLanzarMontoMinimo() {
        CreateCreditRequest req = new CreateCreditRequest(
                new BigDecimal("499"), 12, new BigDecimal("2000"), "X");

        assertThatThrownBy(() -> service.create(req, "jperez"))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("MONTO_MINIMO"));
    }

    @Test
    void create_debeLanzarMontoMaximo() {
        CreateCreditRequest req = new CreateCreditRequest(
                new BigDecimal("50001"), 12, new BigDecimal("2000"), "X");

        assertThatThrownBy(() -> service.create(req, "jperez"))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("MONTO_MAXIMO"));
    }

    @Test
    void create_debeLanzarPlazoMinimo() {
        CreateCreditRequest req = new CreateCreditRequest(
                new BigDecimal("5000"), 5, new BigDecimal("2000"), "X");

        assertThatThrownBy(() -> service.create(req, "jperez"))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("PLAZO_MINIMO"));
    }

    @Test
    void create_debeLanzarPlazoMaximo() {
        CreateCreditRequest req = new CreateCreditRequest(
                new BigDecimal("5000"), 61, new BigDecimal("2000"), "X");

        assertThatThrownBy(() -> service.create(req, "jperez"))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("PLAZO_MAXIMO"));
    }

    // ── cambiarEstado ─────────────────────────────────────────────────────────

    @Test
    void cambiarEstado_debeAprobarSolicitudPendiente() {
        when(repository.findById(10L)).thenReturn(Optional.of(solicitudPendiente(10L)));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CreditResponse r = service.cambiarEstado(10L,
                new ChangeStatusRequest(CreditStatus.APROBADO, "Buen historial"));

        assertThat(r.estado()).isEqualTo(CreditStatus.APROBADO);
        assertThat(r.comentario()).isEqualTo("Buen historial");
    }

    @Test
    void cambiarEstado_debeRechazarSolicitudPendiente() {
        when(repository.findById(11L)).thenReturn(Optional.of(solicitudPendiente(11L)));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        CreditResponse r = service.cambiarEstado(11L,
                new ChangeStatusRequest(CreditStatus.RECHAZADO, "Ingresos insuficientes"));

        assertThat(r.estado()).isEqualTo(CreditStatus.RECHAZADO);
    }

    @Test
    void cambiarEstado_debeLanzarSiComentarioNulo() {
        assertThatThrownBy(() -> service.cambiarEstado(1L,
                new ChangeStatusRequest(CreditStatus.APROBADO, null)))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("COMENTARIO_REQUERIDO"));
    }

    @Test
    void cambiarEstado_debeLanzarSiComentarioVacio() {
        assertThatThrownBy(() -> service.cambiarEstado(1L,
                new ChangeStatusRequest(CreditStatus.APROBADO, "   ")))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("COMENTARIO_REQUERIDO"));
    }

    @Test
    void cambiarEstado_debeLanzarSiEstadoDestinoEsPendiente() {
        when(repository.findById(12L)).thenReturn(Optional.of(solicitudPendiente(12L)));

        assertThatThrownBy(() -> service.cambiarEstado(12L,
                new ChangeStatusRequest(CreditStatus.PENDIENTE, "sin decision")))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("ESTADO_DESTINO_INVALIDO"));
    }

    @Test
    void cambiarEstado_debeLanzarSiSolicitudYaResuelta() {
        CreditApplication aprobada = solicitudPendiente(13L);
        aprobada.setEstado(CreditStatus.APROBADO);
        when(repository.findById(13L)).thenReturn(Optional.of(aprobada));

        assertThatThrownBy(() -> service.cambiarEstado(13L,
                new ChangeStatusRequest(CreditStatus.RECHAZADO, "intento tardio")))
                .isInstanceOfSatisfying(BusinessException.class,
                        e -> assertThat(e.getCodigo()).isEqualTo("SOLICITUD_YA_RESUELTA"));
    }

    // ── getById ───────────────────────────────────────────────────────────────

    @Test
    void getById_debeDevolverSolicitud() {
        when(repository.findById(5L)).thenReturn(Optional.of(solicitudPendiente(5L)));

        CreditResponse r = service.getById(5L);

        assertThat(r.id()).isEqualTo(5L);
    }

    @Test
    void getById_debeLanzarSiNoExiste() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── list ──────────────────────────────────────────────────────────────────

    @Test
    void list_sinFiltro_debeRetornarTodas() {
        when(repository.findAllByOrderByFechaCreacionDesc())
                .thenReturn(List.of(solicitudPendiente(1L), solicitudPendiente(2L)));

        List<CreditResponse> resultado = service.list(null);

        assertThat(resultado).hasSize(2);
    }

    @Test
    void list_conFiltro_debeRetornarSoloPendientes() {
        when(repository.findByEstadoOrderByFechaCreacionDesc(CreditStatus.PENDIENTE))
                .thenReturn(List.of(solicitudPendiente(1L)));

        List<CreditResponse> resultado = service.list(CreditStatus.PENDIENTE);

        assertThat(resultado).hasSize(1);
        assertThat(resultado.get(0).estado()).isEqualTo(CreditStatus.PENDIENTE);
    }

    // ── listarPorUsuario ──────────────────────────────────────────────────────

    @Test
    void listarPorUsuario_debeRetornarSolicitudesDelCliente() {
        Cliente c = cliente();
        when(clienteRepository.findByUsuario("jperez")).thenReturn(Optional.of(c));
        when(repository.findByClienteOrderByFechaCreacionDesc(c))
                .thenReturn(List.of(solicitudPendiente(1L), solicitudPendiente(2L)));

        List<CreditResponse> resultado = service.listarPorUsuario("jperez");

        assertThat(resultado).hasSize(2);
    }
}
