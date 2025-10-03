package ru.nikitinia.gqlclientdata.model.redis;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import ru.nikitinia.gqlclientdata.model.gql.main.DataPackage;

import static ru.nikitinia.gqlclientdata.util.Constant.RedisData.DATA_REDIS;

@Schema(
        name = "Data",
        description = "Модель данных для хранения информации"
)
@Builder
@RedisHash(
        value = DATA_REDIS
)
public record RedisCache(

        String id,

        DataPackage dataPackage,

        @TimeToLive
        Long timeToLive
) {
}
