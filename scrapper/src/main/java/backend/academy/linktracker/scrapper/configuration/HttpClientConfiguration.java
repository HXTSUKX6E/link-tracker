package backend.academy.linktracker.scrapper.configuration;

import backend.academy.linktracker.scrapper.properties.BotProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(BotProperties.class)
public class HttpClientConfiguration {

    @Bean
    public RestClient botRestClient(BotProperties botProperties) {
        return RestClient.builder().baseUrl(botProperties.getBaseUrl()).build();
    }

    @Bean
    public RestClient githubRestClient() {
        return RestClient.builder().baseUrl("https://api.github.com").build();
    }

    @Bean
    public RestClient stackoverflowRestClient() {
        return RestClient.builder().baseUrl("https://api.stackexchange.com/2.3").build();
    }
}
