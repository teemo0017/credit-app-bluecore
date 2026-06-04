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
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CreditApplicationService {

    private static final BigDecimal TASA_ANUAL = new BigDecimal("18.00");

    private final CreditApplicationRepository repository;
    private final ClienteRepository clienteRepository;

    public CreditApplicationService(CreditApplicationRepository repository,
                                    ClienteRepository clienteRepository) {
        this.repository = repository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional
    public CreditResponse create(CreateCreditRequest request, String usuarioJwt) {
        validarSolicitud(request);

        Cliente cliente = clienteRepository.findByUsuario(usuarioJwt)
                .orElseThrow(() -> new UsernameNotFoundException("Cliente no encontrado: " + usuarioJwt));

        BigDecimal cuota = calcularCuotaMensual(request.monto(), request.plazoMeses());

        CreditApplication entidad = CreditApplication.builder()
                .cliente(cliente)
                .monto(request.monto())
                .plazoMeses(request.plazoMeses())
                .tasaInteres(TASA_ANUAL)
                .cuotaMensual(cuota)
                .ingresoMensual(request.ingresoMensual())
                .proposito(request.proposito())
                .estado(CreditStatus.PENDIENTE)
                .comentario("Solicitud pendiente de revision")
                .build();

        return CreditResponse.from(repository.save(entidad));
    }

    @Transactional(readOnly = true)
    public List<CreditResponse> listarPorUsuario(String usuarioJwt) {
        Cliente cliente = clienteRepository.findByUsuario(usuarioJwt)
                .orElseThrow(() -> new UsernameNotFoundException("Cliente no encontrado: " + usuarioJwt));
        return repository.findByClienteOrderByFechaCreacionDesc(cliente)
                .stream().map(CreditResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<CreditResponse> list(CreditStatus estado) {
        List<CreditApplication> resultado = (estado == null)
                ? repository.findAllByOrderByFechaCreacionDesc()
                : repository.findByEstadoOrderByFechaCreacionDesc(estado);
        return resultado.stream().map(CreditResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public CreditResponse getById(Long id) {
        return CreditResponse.from(buscarOLanzar(id));
    }

    @Transactional
    public CreditResponse cambiarEstado(Long id, ChangeStatusRequest request) {
        if (request.comentario() == null || request.comentario().isBlank()) {
            throw new BusinessException("COMENTARIO_REQUERIDO",
                    "El comentario es obligatorio al modificar el estado de una solicitud");
        }

        CreditApplication entidad = buscarOLanzar(id);

        if (request.estado() == CreditStatus.PENDIENTE) {
            throw new BusinessException("ESTADO_DESTINO_INVALIDO",
                    "El estado destino debe ser APROBADO o RECHAZADO");
        }
        if (entidad.getEstado() != CreditStatus.PENDIENTE) {
            throw new BusinessException("SOLICITUD_YA_RESUELTA",
                    "La solicitud ya fue resuelta (estado actual: " + entidad.getEstado() + ") y no puede modificarse");
        }

        entidad.setEstado(request.estado());
        entidad.setComentario(request.comentario());
        return CreditResponse.from(repository.save(entidad));
    }

    private void validarSolicitud(CreateCreditRequest request) {
        BigDecimal monto = request.monto();
        if (monto.compareTo(new BigDecimal("500")) < 0) {
            throw new BusinessException("MONTO_MINIMO",
                    "El monto minimo permitido es $500");
        }
        if (monto.compareTo(new BigDecimal("50000")) > 0) {
            throw new BusinessException("MONTO_MAXIMO",
                    "El monto maximo permitido es $50,000");
        }
        if (request.plazoMeses() < 6) {
            throw new BusinessException("PLAZO_MINIMO",
                    "El plazo minimo es de 6 meses");
        }
        if (request.plazoMeses() > 60) {
            throw new BusinessException("PLAZO_MAXIMO",
                    "El plazo maximo es de 60 meses");
        }
    }

    private CreditApplication buscarOLanzar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe la solicitud con id " + id));
    }

    /**
     * Cuota mensual via formula de amortizacion francesa:
     *   M = P * [r(1+r)^n] / [(1+r)^n - 1]
     */
    private BigDecimal calcularCuotaMensual(BigDecimal monto, int plazoMeses) {
        BigDecimal r = TASA_ANUAL.divide(BigDecimal.valueOf(1200), 10, RoundingMode.HALF_UP);
        BigDecimal unoPlusR = BigDecimal.ONE.add(r);
        BigDecimal potencia = unoPlusR.pow(plazoMeses, new MathContext(10, RoundingMode.HALF_UP));
        BigDecimal numerador = r.multiply(potencia);
        BigDecimal denominador = potencia.subtract(BigDecimal.ONE);
        return monto.multiply(numerador.divide(denominador, 10, RoundingMode.HALF_UP))
                .setScale(2, RoundingMode.HALF_UP);
    }
}
