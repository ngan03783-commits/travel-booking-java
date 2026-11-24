package vn.edu.hcmunre.cntt.travelbooking.config;

import org.h2.tools.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.SQLException;

@Configuration
public class DatabaseConfig {

    /**
     * Bật H2 TCP Server trên cổng 9092 để DBeaver có thể kết nối từ bên ngoài
     * URL kết nối từ DBeaver: jdbc:h2:tcp://localhost:9092/mem:TravelTicketDB;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
     */
    @Bean(initMethod = "start", destroyMethod = "stop")
    public Server h2TcpServer() throws SQLException {
        return Server.createTcpServer("-tcp", "-tcpAllowOthers", "-tcpPort", "9092", "-ifNotExists");
    }
}
