package com.trading.ws.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 【職責】同埠 Demo 靜態資源路由（藍圖目錄 → index.html）。
 * <p>【技巧】Spring Boot 對 {@code /blueprint/} 不會自動解析 {@code index.html}，需明確 redirect。
 * <p>【概念】與 TradingRDBS {@code DemoStaticConfig} 同契約，避免 Demo 入口連結 404。
 * <p>【邊界】只做路徑導向，不負責靜態檔內容。
 */
@Configuration
public class DemoStaticConfig implements WebMvcConfigurer {

    /**
     * 將藍圖目錄 URL 導向實際 HTML。
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addRedirectViewController("/blueprint", "/blueprint/index.html");
        registry.addRedirectViewController("/blueprint/", "/blueprint/index.html");
        registry.addRedirectViewController("/docs", "/docs/codeGraphic.html");
        registry.addRedirectViewController("/docs/", "/docs/codeGraphic.html");
    }
}
