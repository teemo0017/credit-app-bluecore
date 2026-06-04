package com.bluecore.credit.repository;

import com.bluecore.credit.model.Cliente;
import com.bluecore.credit.model.CreditApplication;
import com.bluecore.credit.model.CreditStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CreditApplicationRepository extends JpaRepository<CreditApplication, Long> {

    List<CreditApplication> findByEstadoOrderByFechaCreacionDesc(CreditStatus estado);

    List<CreditApplication> findAllByOrderByFechaCreacionDesc();

    List<CreditApplication> findByClienteOrderByFechaCreacionDesc(Cliente cliente);
}
