package br.com.tonspersonalizados.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.Map;

@Configuration
public class RedisCacheConfig {

        @Bean
        public RedisCacheManager redisCacheManager(
                        RedisConnectionFactory connectionFactory,
                        ObjectMapper objectMapper) {
                var jsonSerializer = new GenericJacksonJsonRedisSerializer(objectMapper);
                var defaultConfiguration = RedisCacheConfiguration.defaultCacheConfig()
                                .serializeValuesWith(RedisSerializationContext.SerializationPair
                                                .fromSerializer(jsonSerializer))
                                .disableCachingNullValues()
                                .prefixCacheNameWith("tons::")
                                .entryTtl(Duration.ofMinutes(5));

                var cacheConfigurations = Map.of(
                                "produtos", defaultConfiguration.entryTtl(Duration.ofSeconds(30)),
                                "produtosPorCategoria", defaultConfiguration.entryTtl(Duration.ofSeconds(30)),
                                "produtoPorId", defaultConfiguration.entryTtl(Duration.ofMinutes(10)),
                                "categorias", defaultConfiguration.entryTtl(Duration.ofMinutes(5)),
                                "acessos", defaultConfiguration.entryTtl(Duration.ofMinutes(30)),
                                "funcionarios", defaultConfiguration.entryTtl(Duration.ofMinutes(15)),
                                "usuarioPerfil", defaultConfiguration.entryTtl(Duration.ofMinutes(5)),
                                "clientes", defaultConfiguration.entryTtl(Duration.ofMinutes(2)));

                return RedisCacheManager.builder(connectionFactory)
                                .cacheDefaults(defaultConfiguration)
                                .withInitialCacheConfigurations(cacheConfigurations)
                                .build();
        }
}
