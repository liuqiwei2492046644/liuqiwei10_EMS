package com.lqw.demo_2;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

@SpringBootApplication
@MapperScan("com.lqw.demo_2.mapper")
public class Demo2Application {

    public static void main(String[] args) {

        
        ConfigurableApplicationContext context = SpringApplication.run(Demo2Application.class, args);
        Environment env = context.getEnvironment();
        


    }

}
