package com.smhrd.shinaneco.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smhrd.shinaneco.entity.WorkAddress;

public interface WorkAddressRepository extends JpaRepository<WorkAddress, Long> {
}