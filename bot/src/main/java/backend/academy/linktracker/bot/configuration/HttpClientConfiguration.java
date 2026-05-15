package backend.academy.linktracker.bot.configuration;

import backend.academy.linktracker.bot.properties.ScrapperProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(ScrapperProperties.class)
public class HttpClientConfiguration {

    @Bean
    public RestClient scrapperRestClient(ScrapperProperties properties) {
        return RestClient.builder().baseUrl(properties.getBaseUrl()).build();
    }
}
