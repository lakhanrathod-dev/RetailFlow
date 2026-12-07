package com.retailflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.retailflow.entity.SalesOrder;

public interface SalesOrderRepository extends JpaRepository<SalesOrder, Long> {

}
