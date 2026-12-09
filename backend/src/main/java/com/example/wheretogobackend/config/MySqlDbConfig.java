package com.example.wheretogobackend.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

// Конфигурационный класс для подключения и настройки базы данных MySQL
@Configuration

// Включаем JPA-репозитории, расположенные в указанном пакете,
// и связываем их с соответствующими компонентами MySQL
@EnableJpaRepositories(
        // Пакет, в котором находятся репозитории для работы с MySQL
        basePackages = "com.example.wheretogobackend.mysql.repository",

        // Указываем фабрику EntityManager, которая будет использоваться репозиториями
        entityManagerFactoryRef = "mysqlEntityManagerFactory",

        // Указываем менеджер транзакций для MySQL
        transactionManagerRef = "mysqlTransactionManager"
)
public class MySqlDbConfig {

    // Создаем основной источник данных для подключения к MySQL
    @Primary
    @Bean(name = "mysqlDataSource")

    // Загружаем настройки подключения из application.properties
    // по префиксу spring.datasource.mysql
    @ConfigurationProperties(prefix = "spring.datasource.mysql")
    public DataSource dataSource() {

        // Создаем источник данных на основе указанных настроек
        return DataSourceBuilder.create().build();
    }

    // Создаем фабрику EntityManager для работы с сущностями MySQL
    @Primary
    @Bean(name = "mysqlEntityManagerFactory")
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(
            EntityManagerFactoryBuilder builder,

            // Получаем источник данных MySQL по имени бина
            @Qualifier("mysqlDataSource") DataSource dataSource) {

        // Создаем карту дополнительных настроек Hibernate
        Map<String, Object> properties = new HashMap<>();

        // Отключаем автоматическое создание и изменение структуры таблиц
        properties.put("hibernate.hbm2ddl.auto", "none");

        // Указываем диалект Hibernate для работы с MySQL
        properties.put("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");

        // Настраиваем фабрику EntityManager
        return builder

                // Указываем источник данных для подключения к MySQL
                .dataSource(dataSource)

                // Указываем пакет, в котором находятся JPA-сущности MySQL
                .packages("com.example.wheretogobackend.mysql.entity")

                // Задаем имя persistence unit для данной базы данных
                .persistenceUnit("mysql")

                // Передаем дополнительные настройки Hibernate
                .properties(properties)

                // Создаем и возвращаем фабрику EntityManager
                .build();
    }

    // Создаем менеджер транзакций для управления операциями с MySQL
    @Primary
    @Bean(name = "mysqlTransactionManager")
    public PlatformTransactionManager transactionManager(

            // Получаем фабрику EntityManager для MySQL
            @Qualifier("mysqlEntityManagerFactory")
            LocalContainerEntityManagerFactoryBean entityManagerFactory) {

        // Создаем JpaTransactionManager,
        // который обеспечивает выполнение операций в рамках транзакций
        return new JpaTransactionManager(entityManagerFactory.getObject());
    }
}