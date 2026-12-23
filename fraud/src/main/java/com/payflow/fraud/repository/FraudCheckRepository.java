package com.payflow.fraud.repository;

import com.payflow.fraud.entity.FraudCheck;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FraudCheckRepository extends JpaRepository<FraudCheck, UUID> {
}
