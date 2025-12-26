package com.example.demo.utils;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
public class PlaywrightManager {

    private final Playwright playwright;
    private final Browser browser;

    public PlaywrightManager() {
        playwright = Playwright.create();
        browser = playwright.chromium().launch(
                new BrowserType.LaunchOptions()
                        .setHeadless(true)
                        .setSlowMo(0) // 关闭慢动作
                        .setArgs(Arrays.asList(new String[]{
                                "--disable-gpu", // 禁用GPU加速（减少资源占用）
                                "--disable-images", // 双重禁用图片（路由拦截+浏览器参数）
                                "--disable-extensions", // 禁用扩展
                                "--disable-plugins", // 禁用插件
                                "--disable-notifications", // 禁用通知
                                "--no-sandbox", // 关闭沙箱（Linux下提速）
                                "--disable-web-security" // 关闭跨域检查（非必要，可选）
                        }))
        );
    }

    public BrowserContext newContext() {
        return browser.newContext();
    }

    @PreDestroy
    public void close() {
        browser.close();
        playwright.close();
    }
}