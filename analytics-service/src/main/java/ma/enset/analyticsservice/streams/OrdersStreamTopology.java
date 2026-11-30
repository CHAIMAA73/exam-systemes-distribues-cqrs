package ma.enset.analyticsservice.streams;

import ma.enset.analyticsservice.model.OrderMessage;
import ma.enset.analyticsservice.model.OrderStats;
import ma.enset.analyticsservice.model.WindowStats;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.utils.Bytes;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.*;
import org.apache.kafka.streams.state.WindowStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.serializer.JsonSerde;

import java.time.Duration;

/**
 * Topologie Kafka Streams : nombre et montant total des commandes
 * sur des fenêtres temporelles « tumbling » de 5 secondes.
 */
@Configuration
public class OrdersStreamTopology {
    public static final String STATS_STORE = "orders-stats-store";
    public static final String STATS_TOPIC = "orders-stats";
    public static final Duration WINDOW_SIZE = Duration.ofSeconds(5);

    @Bean
    public KStream<String, OrderMessage> ordersStream(StreamsBuilder builder,
                                                      @Value("${app.kafka.orders-topic:orders-events}") String topic) {
        JsonSerde<OrderMessage> orderSerde = new JsonSerde<>(OrderMessage.class).ignoreTypeHeaders().noTypeInfo();
        JsonSerde<OrderStats> statsSerde = new JsonSerde<>(OrderStats.class).ignoreTypeHeaders().noTypeInfo();
        JsonSerde<WindowStats> windowSerde = new JsonSerde<>(WindowStats.class).ignoreTypeHeaders().noTypeInfo();

        KStream<String, OrderMessage> stream = builder.stream(topic, Consumed.with(Serdes.String(), orderSerde));

        stream
                // une seule clé : on agrège toutes les commandes ensemble
                .groupBy((key, order) -> "ALL", Grouped.with(Serdes.String(), orderSerde))
                .windowedBy(TimeWindows.ofSizeWithNoGrace(WINDOW_SIZE))
                .aggregate(OrderStats::new,
                        (key, order, stats) -> stats.add(order.getTotal()),
                        Materialized.<String, OrderStats, WindowStore<Bytes, byte[]>>as(STATS_STORE)
                                .withKeySerde(Serdes.String())
                                .withValueSerde(statsSerde))
                .toStream()
                .map((windowedKey, stats) -> KeyValue.pair(windowedKey.key(), new WindowStats(
                        windowedKey.window().start(), windowedKey.window().end(), stats.getCount(), stats.getTotal())))
                .to(STATS_TOPIC, Produced.with(Serdes.String(), windowSerde));

        return stream;
    }
}
