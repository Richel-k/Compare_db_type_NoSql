package com.benchmark.config;

import com.couchbase.client.java.Cluster;
import com.couchbase.client.java.ClusterOptions;
import com.couchbase.client.java.Bucket;
import com.couchbase.client.java.Collection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class CouchbaseConfig {

    @Value("${couchbase.connection-string}")
    private String connectionString;

    @Value("${couchbase.username}")
    private String username;

    @Value("${couchbase.password}")
    private String password;

    @Value("${couchbase.bucket}")
    private String bucketName;

    @Bean(destroyMethod = "disconnect")
    public Cluster couchbaseCluster() {
        return Cluster.connect(
                connectionString,
                ClusterOptions.clusterOptions(username, password)
                        .environment(env -> env
                                .timeoutConfig(timeout -> timeout
                                        .connectTimeout(Duration.ofSeconds(10))
                                        .kvTimeout(Duration.ofSeconds(5)))));
    }

    @Bean
    public Bucket couchbaseBucket(Cluster cluster) {
        Bucket bucket = cluster.bucket(bucketName);
        // Attendre que le bucket soit prêt (max 10s)
        bucket.waitUntilReady(Duration.ofSeconds(10));
        return bucket;
    }

    @Bean
    public Collection couchbaseCollection(Bucket bucket) {
        // Collection par défaut du bucket
        return bucket.defaultCollection();
    }
}