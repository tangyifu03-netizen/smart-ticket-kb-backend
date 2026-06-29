package com.tangyifu.ticketkb;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan("com.tangyifu.ticketkb.mapper")
@SpringBootApplication
public class TicketKbApplication {
    public static void main(String[] args) {
        SpringApplication.run(TicketKbApplication.class, args);
    }
}
