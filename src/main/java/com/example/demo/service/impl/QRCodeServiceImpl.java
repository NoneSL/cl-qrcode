package com.example.demo.service.impl;

import com.example.demo.entity.ResolveResult;
import com.example.demo.service.QRCodeService;
import com.example.demo.utils.PlaywrightManager;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.WaitUntilState;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class QRCodeServiceImpl implements QRCodeService {
    @Autowired
    private PlaywrightManager manager;
    //通过无头浏览器解析
    @Override
    public ResolveResult decodeQRCode(String url) {

            try (BrowserContext context = manager.newContext()) {
                Page page = context.newPage();
                page.route("**/*", route -> {
                    String type = route.request().resourceType();
                    if ("image".equals(type)
                            || "font".equals(type)
                            || "media".equals(type)
                            ) {
                        route.abort();
                    }else if ("stylesheet".equals(type)) {
                        // 放行CSS请求，但返回空内容（不阻塞后续script）
                        route.fulfill(new Route.FulfillOptions()
                                .setStatus(200)
                                .setContentType("text/css")
                                .setBody("")); // 空CSS
                    }  else {
                        route.resume();
                    }
                });
                page.navigate(
                        url,
                        new Page.NavigateOptions()
                                .setWaitUntil(WaitUntilState.NETWORKIDLE)
//                                .setTimeout(18000)
                );
                // URL 稳定即可
//                page.waitForURL("**?*rlid=*", new Page.WaitForURLOptions().setTimeout(8000));

                return new ResolveResult(
                        page.url(),
                        page.content()
                );
            }
        }

    @Override
    public String getContent(String url) {
        ResolveResult result = decodeQRCode(url);
        Document doc = Jsoup.parse(result.html());
        // 正则匹配：中文字段 + 冒号 + 非字段内容
        Pattern pattern = Pattern.compile("(产品名称|物料编码|批号|生产日期|数量)：([^产品名称物料编码批号生产日期数量]+)");
        Matcher matcher = pattern.matcher(doc.title());
        Map<String, String> map = new LinkedHashMap<>();
        while (matcher.find()) {
            String key = matcher.group(1).trim();
            String value = matcher.group(2).trim();
            map.put(key, value);
        }

        // 转 JSON
        ObjectMapper mapper = new ObjectMapper();
        try {
            String json = mapper.writerWithDefaultPrettyPrinter().writeValueAsString(map);
            return json ;  // 自动去掉 <title> 标签，返回文本
        } catch (JacksonException e) {
            throw new RuntimeException(e);
        }
    }

}
