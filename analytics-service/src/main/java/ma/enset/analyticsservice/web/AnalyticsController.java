package ma.enset.analyticsservice.web;

import ma.enset.analyticsservice.model.OrderStats;
import ma.enset.analyticsservice.model.WindowStats;
import ma.enset.analyticsservice.streams.OrdersStreamTopology;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.KeyValue;
import org.apache.kafka.streams.StoreQueryParameters;
import org.apache.kafka.streams.state.QueryableStoreTypes;
import org.apache.kafka.streams.state.ReadOnlyWindowStore;
import org.apache.kafka.streams.state.WindowStoreIterator;
import org.springframework.kafka.config.StreamsBuilderFactoryBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Interrogation interactive (Interactive Queries) du state store Kafka Streams. */
@RestController
@RequestMapping("/analytics")
public class AnalyticsController {
    private final StreamsBuilderFactoryBean factoryBean;

    public AnalyticsController(StreamsBuilderFactoryBean factoryBean) {
        this.factoryBean = factoryBean;
    }

    /** Statistiques des fenêtres de 5 s sur les {@code seconds} dernières secondes. */
    @GetMapping("/stats")
    public List<WindowStats> stats(@RequestParam(defaultValue = "60") long seconds) {
        KafkaStreams streams = factoryBean.getKafkaStreams();
        List<WindowStats> result = new ArrayList<>();
        if (streams == null || streams.state() != KafkaStreams.State.RUNNING) return result;
        ReadOnlyWindowStore<String, OrderStats> store = streams.store(StoreQueryParameters.fromNameAndType(
                OrdersStreamTopology.STATS_STORE, QueryableStoreTypes.windowStore()));
        Instant now = Instant.now();
        long size = OrdersStreamTopology.WINDOW_SIZE.toMillis();
        try (WindowStoreIterator<OrderStats> it = store.fetch("ALL", now.minusSeconds(seconds), now)) {
            while (it.hasNext()) {
                KeyValue<Long, OrderStats> kv = it.next();
                result.add(new WindowStats(kv.key, kv.key + size, kv.value.getCount(), kv.value.getTotal()));
            }
        }
        return result;
    }

    /** Fenêtre courante (les 5 dernières secondes). */
    @GetMapping("/current")
    public WindowStats current() {
        List<WindowStats> all = stats(5);
        return all.isEmpty()
                ? new WindowStats(System.currentTimeMillis(), System.currentTimeMillis() + 5000, 0, 0)
                : all.get(all.size() - 1);
    }
}
