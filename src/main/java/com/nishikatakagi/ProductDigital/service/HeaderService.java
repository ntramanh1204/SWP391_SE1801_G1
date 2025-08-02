package com.nishikatakagi.ProductDigital.service;

import com.nishikatakagi.ProductDigital.model.Header;

import java.util.List;

public interface HeaderService {
    List<Header> getAllHeaders();
    Header getHeaderById(Long id);
    Header createHeader(Header header);
    Header updateHeader(Long id, Header headerDetails);
    void deleteHeader(Long id);

}