package com.smhrd.shinaneco.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.smhrd.shinaneco.entity.Country;
@Repository
public interface CountryRepository extends JpaRepository<Country, Long> {

}
