package ru.nikitinia.gqlclientdata.component.redis;

import org.springframework.data.keyvalue.repository.KeyValueRepository;
import ru.nikitinia.gqlclientdata.model.redis.RedisCache;

@org.springframework.stereotype.Repository
public interface Repository extends KeyValueRepository<RedisCache, String> {

}
