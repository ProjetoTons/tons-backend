package br.com.tonspersonalizados.config;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class RedisCacheConfigTest {

    @Test
    void deveConfigurarOsCachesDeProdutosECategorias() {
        RedisCacheManager cacheManager = new RedisCacheConfig().redisCacheManager(
                mock(RedisConnectionFactory.class),
                new ObjectMapper());

        assertNotNull(cacheManager.getCache("produtos"));
        assertNotNull(cacheManager.getCache("produtosPorCategoria"));
        assertNotNull(cacheManager.getCache("produtoPorId"));
        assertNotNull(cacheManager.getCache("categorias"));
    }
}
