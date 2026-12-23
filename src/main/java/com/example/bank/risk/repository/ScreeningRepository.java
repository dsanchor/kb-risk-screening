package com.example.bank.risk.repository;

import com.example.bank.risk.domain.Screening;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScreeningRepository extends JpaRepository<Screening, String> {}
