package com.example.customer_service.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.customer_service.entity.OutboxEvent;


	public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
	    List<OutboxEvent> findTop100ByPublishedAtIsNullOrderByIdAsc();
	}
