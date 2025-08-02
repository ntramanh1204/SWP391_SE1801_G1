package com.nishikatakagi.ProductDigital.repository;

import com.nishikatakagi.ProductDigital.model.Header;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HeaderRepository extends JpaRepository<Header, Long> {

}