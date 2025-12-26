package com.example.demo.service;


import com.example.demo.entity.ResolveResult;

public interface QRCodeService {
    public ResolveResult decodeQRCode(String url);
    public String getContent(String url);
}
