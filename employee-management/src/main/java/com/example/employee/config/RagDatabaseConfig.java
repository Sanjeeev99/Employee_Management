package com.example.employee.config;

import javax.sql.DataSource;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgDistanceType;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore.PgIndexType;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class RagDatabaseConfig {

    @Value("${rag.datasource.url}")
    private String url;

    @Value("${rag.datasource.username}")
    private String username;

    @Value("${rag.datasource.password}")
    private String password;

    @Bean(name = "ragJdbcTemplate")
    public JdbcTemplate ragJdbcTemplate() {
        DataSource dataSource = DataSourceBuilder.create()
                .driverClassName("org.postgresql.Driver")
                .url(url)
                .username(username)
                .password(password)
                .build();

        return new JdbcTemplate(dataSource);
    }

    @Bean
    public VectorStore vectorStore(
            @Qualifier("ragJdbcTemplate") JdbcTemplate ragJdbcTemplate,
            EmbeddingModel embeddingModel) {
        return PgVectorStore.builder(ragJdbcTemplate, embeddingModel)
                .dimensions(768)
                .distanceType(PgDistanceType.COSINE_DISTANCE)
                .indexType(PgIndexType.HNSW)
                .initializeSchema(true)
                .build();
    }
}


//before Spring-AI

//package com.example.employee.config;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.jdbc.core.JdbcTemplate;
//
//import org.postgresql.ds.PGSimpleDataSource;
//
//@Configuration
//public class RagDatabaseConfig {
//
//    @Value("${rag.datasource.url}")
//    private String url;
//
//    @Value("${rag.datasource.username}")
//    private String username;
//
//    @Value("${rag.datasource.password}")
//    private String password;
//
//    @Bean
//    public JdbcTemplate ragJdbcTemplate() {
//
//        PGSimpleDataSource dataSource =
//                new PGSimpleDataSource();
//
//        dataSource.setUrl(url);
//        dataSource.setUser(username);
//        dataSource.setPassword(password);
//
//        return new JdbcTemplate(dataSource);
//    }
//}