package ru.yanin.stashbox.repository

import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers

@DataJpaTest
@AutoConfigureTestDatabase(replace = NONE)
@Testcontainers
abstract class AbstractDbIntegrationTest {
    companion object {
        @JvmStatic
        @ServiceConnection
        @Container
        val postgres = PostgreSQLContainer<Nothing>("postgres:18-alpine")
    }
}
