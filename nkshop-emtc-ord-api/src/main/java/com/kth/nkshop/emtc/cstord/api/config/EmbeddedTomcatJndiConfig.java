/**
 * [KShopping] version [1.0.0]
 *
 * Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 * This is a proprietary software of kth corp, and you may not use this file except in compliance
 * with license agreement with kth corp. Any redistribution or use of this software, with or without
 * modification shall be strictly prohibited without prior written approval of kth corp, and the
 * copyright notice above does not evidence any actual or intended publication of such software.
 *
 */
package com.kth.nkshop.emtc.cstord.api.config;

import org.apache.catalina.Context;
import org.apache.catalina.startup.Tomcat;
import org.apache.tomcat.util.descriptor.web.ContextResource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.embedded.tomcat.TomcatWebServer;
import org.springframework.boot.web.servlet.server.ServletWebServerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import com.kth.nkshop.common.encrypt.Aes256Cipher;

/**
 * Embedded tomcat에 resource 등록하는 클래스 운영에서는 실제 tomcat에 설정하는 부분이므로 필요 없는 클래스
 * 
 * @author stkim7
 * @since 2018.10.29
 * @version 1.0.0
 * @see
 * 
 *      <pre>
 * << 개정이력(Modification information) >>
 * 
 *  수정일      수정자        수정내용
 * ----------    ---------      ------------
 * 2018.10.29  stkim7       최초작성
 *      </pre>
 */

@Configuration
@ConditionalOnProperty(name = "spring.profiles.active", havingValue = "local")
public class EmbeddedTomcatJndiConfig {
    // main db setting
    @Value("${mainDb.jndiName}")
    private String mainDbJndiName;

    @Value("${mainDb.driverClassName}")
    private String mainDbDriverClassName;

    @Value("${mainDb.jdbcUrl}")
    private String mainDbJdbcUrl;

    @Value("${mainDb.username}")
    private String mainDbUsername;

    @Value("${mainDb.password}")
    private String mainDbPassword;

    @Value("${mainDb.maximumPoolSize}")
    private String mainDbMaximumPoolSize;

    @Value("${mainDb.minimumIdle}")
    private String mainDbMinimumIdle;

    @Value("${mainDb.connectionTimeout}")
    private String mainDbConnectionTimeout;

    @Value("${mainDb.cachePrepStmts}")
    private String mainDbCachePrepStmts;

    @Value("${mainDb.prepStmtCacheSize}")
    private String mainDbPrepStmtCacheSize;

    @Value("${mainDb.prepStmtCacheSqlLimit}")
    private String mainDbPrepStmtCacheSqlLimit;

    // display db setting read only
    @Value("${dspDb.jndiName}")
    private String dspDbJndiName;

    @Value("${dspDb.driverClassName}")
    private String dspDbDriverClassName;

    @Value("${dspDb.jdbcUrl}")
    private String dspDbJdbcUrl;

    @Value("${dspDb.username}")
    private String dspDbUsername;

    @Value("${dspDb.password}")
    private String dspDbPassword;

    @Value("${dspDb.maximumPoolSize}")
    private String dspDbMaximumPoolSize;

    @Value("${dspDb.minimumIdle}")
    private String dspDbMinimumIdle;

    @Value("${dspDb.connectionTimeout}")
    private String dspDbConnectionTimeout;

    @Value("${dspDb.cachePrepStmts}")
    private String dspDbCachePrepStmts;

    @Value("${dspDb.prepStmtCacheSize}")
    private String dspDbPrepStmtCacheSize;

    @Value("${dspDb.prepStmtCacheSqlLimit}")
    private String dspDbPrepStmtCacheSqlLimit;
    
    // display db setting writable
    @Value("${dspDb.writable.driverClassName}")
    private String dspDbWritableDriverClassName;

    @Value("${dspDb.writable.jdbcUrl}")
    private String dspDbWritableJdbcUrl;

    @Value("${dspDb.writable.username}")
    private String dspDbWritableUsername;

    @Value("${dspDb.writable.password}")
    private String dspDbWritablePassword;

    @Value("${dspDb.writable.maximumPoolSize}")
    private String dspDbWritableMaximumPoolSize;

    @Value("${dspDb.writable.minimumIdle}")
    private String dspDbWritableMinimumIdle;

    @Value("${dspDb.writable.connectionTimeout}")
    private String dspDbWritableConnectionTimeout;

    @Value("${dspDb.writable.cachePrepStmts}")
    private String dspDbWritableCachePrepStmts;

    @Value("${dspDb.writable.prepStmtCacheSize}")
    private String dspDbWritablePrepStmtCacheSize;

    @Value("${dspDb.writable.prepStmtCacheSqlLimit}")
    private String dspDbWritablePrepStmtCacheSqlLimit;

    @Autowired
    private Aes256Cipher cipher;

    // embedded tomcat jndi 설정 (서버에서는 직접 톰캣에 설정하므로 필요없는 부분)
    // profile이 local일 경우만 수행함
    @Bean
    public ServletWebServerFactory servletContainer() {
        TomcatServletWebServerFactory tomcat = new TomcatServletWebServerFactory() {
            @Override
            protected TomcatWebServer getTomcatWebServer(Tomcat tomcat) {
                tomcat.enableNaming();

                return super.getTomcatWebServer(tomcat);
            }

            @Override
            protected void postProcessContext(Context context) {
                // main db jndi 등록
                ContextResource mainDbResource = new ContextResource();

                mainDbResource.setName("jdbc/oracleDB");
                mainDbResource.setAuth("Container");
                mainDbResource.setProperty("factory", "com.zaxxer.hikari.HikariJNDIFactory");
                mainDbResource.setType("javax.sql.DataSource");
                mainDbResource.setProperty("driverClassName", mainDbDriverClassName);
                mainDbResource.setProperty("jdbcUrl", mainDbJdbcUrl);
                mainDbResource.setProperty("username", cipher.decrypt(mainDbUsername));
                mainDbResource.setProperty("password", cipher.decrypt(mainDbPassword));
                mainDbResource.setProperty("autoCommit", "false");

                mainDbResource.setProperty("maximumPoolSize", mainDbMaximumPoolSize);
                mainDbResource.setProperty("minimumIdle", mainDbMinimumIdle);
                mainDbResource.setProperty("connectionTimeout", mainDbConnectionTimeout);
                mainDbResource.setProperty("cachePrepStmts", mainDbCachePrepStmts);
                mainDbResource.setProperty("prepStmtCacheSize", mainDbPrepStmtCacheSize);
                mainDbResource.setProperty("prepStmtCacheSqlLimit", mainDbPrepStmtCacheSqlLimit);

                context.getNamingResources().addResource(mainDbResource);

                // dsp db jndi 등록 read only
                ContextResource dspDbresource = new ContextResource();

                dspDbresource.setName("jdbc/mysqlDB");
                dspDbresource.setAuth("Container");
                dspDbresource.setProperty("factory", "com.zaxxer.hikari.HikariJNDIFactory");
                dspDbresource.setType("javax.sql.DataSource");
                dspDbresource.setProperty("driverClassName", dspDbDriverClassName);
                dspDbresource.setProperty("jdbcUrl", dspDbJdbcUrl);
                dspDbresource.setProperty("username", cipher.decrypt(dspDbUsername));
                dspDbresource.setProperty("password", cipher.decrypt(dspDbPassword));
                dspDbresource.setProperty("autoCommit", "false");

                dspDbresource.setProperty("maximumPoolSize", dspDbMaximumPoolSize);
                dspDbresource.setProperty("minimumIdle", dspDbMinimumIdle);
                dspDbresource.setProperty("connectionTimeout", dspDbConnectionTimeout);
                dspDbresource.setProperty("cachePrepStmts", dspDbCachePrepStmts);
                dspDbresource.setProperty("prepStmtCacheSize", dspDbPrepStmtCacheSize);
                dspDbresource.setProperty("prepStmtCacheSqlLimit", dspDbPrepStmtCacheSqlLimit);

                context.getNamingResources().addResource(dspDbresource);
                
                // dsp db jndi 등록 writable
                ContextResource dspDbWritableResource = new ContextResource();

                dspDbWritableResource.setName("jdbc/mysqlWritableDB");
                dspDbWritableResource.setAuth("Container");
                dspDbWritableResource.setProperty("factory", "com.zaxxer.hikari.HikariJNDIFactory");
                dspDbWritableResource.setType("javax.sql.DataSource");
                dspDbWritableResource.setProperty("driverClassName", dspDbWritableDriverClassName);
                dspDbWritableResource.setProperty("jdbcUrl", dspDbWritableJdbcUrl);
                dspDbWritableResource.setProperty("username", cipher.decrypt(dspDbWritableUsername));
                dspDbWritableResource.setProperty("password", cipher.decrypt(dspDbWritablePassword));
                dspDbWritableResource.setProperty("autoCommit", "false");

                dspDbWritableResource.setProperty("maximumPoolSize", dspDbWritableMaximumPoolSize);
                dspDbWritableResource.setProperty("minimumIdle", dspDbWritableMinimumIdle);
                dspDbWritableResource.setProperty("connectionTimeout", dspDbWritableConnectionTimeout);
                dspDbWritableResource.setProperty("cachePrepStmts", dspDbWritableCachePrepStmts);
                dspDbWritableResource.setProperty("prepStmtCacheSize", dspDbWritablePrepStmtCacheSize);
                dspDbWritableResource.setProperty("prepStmtCacheSqlLimit", dspDbWritablePrepStmtCacheSqlLimit);

                context.getNamingResources().addResource(dspDbWritableResource);
            }
        };

        return tomcat;
    }
}
