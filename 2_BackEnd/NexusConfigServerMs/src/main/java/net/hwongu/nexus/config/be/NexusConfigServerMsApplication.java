package net.hwongu.nexus.config.be;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

@EnableConfigServer
@SpringBootApplication
public class NexusConfigServerMsApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexusConfigServerMsApplication.class, args);
    }

}
