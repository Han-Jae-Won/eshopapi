/**
 * [KShopping] version [1.0.0]
 *
 *  Copyright ⓒ [2018] kth corp. All rights reserved.
 *
 *  This is a proprietary software of kth corp, and you may not use this file except in
 *  compliance with license agreement with kth corp. Any redistribution or use of this
 *  software, with or without modification shall be strictly prohibited without prior written
 *  approval of kth corp, and the copyright notice above does not evidence any actual or
 *  intended publication of such software.
 *
 */

package com.kth.nkshop.emtc.cstord.api.config;

import javax.naming.NamingException;
import javax.sql.DataSource;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jndi.JndiObjectFactoryBean;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import net.sf.log4jdbc.Log4jdbcProxyDataSource;
import net.sf.log4jdbc.tools.Log4JdbcCustomFormatter;
import net.sf.log4jdbc.tools.LoggingType;

/**
 * DspDb Writable Datasource 설정하는 클래스
 * 
 * @author changhohur
 * @since 2019.02.08
 * @version 1.0.0
 * @see
 * 
 * <pre>
 * << 개정이력(Modification information) >>
 * 
 *  수정일      수정자        수정내용
 * ----------    ---------      ------------
 * 2019.02.08  changhohur       최초작성
 * </pre>
 */

@Configuration
@EnableTransactionManagement
@MapperScan(value = "com.kth.nkshop.emtc.cstord.api.dao.dspdbwritable", sqlSessionFactoryRef = "dspWritableSqlSessionFactory")
public class DspDbWritableConfig {
      private static final Logger LOG = LoggerFactory.getLogger(DspDbWritableConfig.class);
      
      /* jndiName */
      @Value("${dspDb.writable.jndiName}")
      private String dspDbWritableJndiName;
      
      /**
       * SqlSessionFactory를 설정하는 메소드
       * @param jndiDataSource tomcat에서 설정하는 resource name
       * @param context spring application context
       * @return SqlSessionFactory
       */
      @Bean(name = "dspWritableSqlSessionFactory")
      public SqlSessionFactory dspWritableSqlSessionFactory( @Qualifier("dspWritableDataSource") DataSource dataSource, ApplicationContext context) {
            SqlSessionFactory sqlFactory = null;
            
            try {
                  SqlSessionFactoryBean sessionFactoryBean = new SqlSessionFactoryBean();
                  sessionFactoryBean.setDataSource(dataSource);
                  sessionFactoryBean.setConfigLocation(context.getResource("classpath:mapper/dspdbwritable/MybatisConfig.xml"));
                  sessionFactoryBean.setMapperLocations(context.getResources("classpath:mapper/dspdbwritable/**/*Mapper*.xml"));
                  sqlFactory = sessionFactoryBean.getObject();
            } catch (Exception ex) {
                  LOG.error("", ex);
            }

            return sqlFactory;
      }

      /**
       * 트랜잭션 처리를 위한 트랜잭션 매니저
       * @param jndiDataSource
       * @return DataSourceTransactionManager
       */
      @Bean(name = "dspWritableTxManager")
      public DataSourceTransactionManager dspWritableTxManager(@Qualifier("dspWritableDataSource") DataSource dataSource) {
            DataSourceTransactionManager txManager = new DataSourceTransactionManager(dataSource);
            txManager.setGlobalRollbackOnParticipationFailure(false);

            return txManager;
      }
      
      /**
       * 톰캣에서 설정한 jndi name으로 바인딩하여 Datasource를 생성
       * @return DataSource
       * @throws IllegalArgumentException
       * @throws NamingException
       */
      @Bean(name="dspWritableDataSourceSpy")
      public DataSource dspWritableDataSourceSpy() throws IllegalArgumentException, NamingException {
            JndiObjectFactoryBean bean = new JndiObjectFactoryBean();
            bean.setJndiName(dspDbWritableJndiName);
            bean.setProxyInterface(DataSource.class);
            bean.setLookupOnStartup(true);
            bean.afterPropertiesSet();

            return (DataSource) bean.getObject();
      }
      
      @Bean(name="dspWritableDataSource")
      public DataSource dspWritableDataSourceSql() throws IllegalArgumentException, NamingException {
          Log4jdbcProxyDataSource log4jdbResources = new Log4jdbcProxyDataSource(dspWritableDataSourceSpy());
          Log4JdbcCustomFormatter queryFormatter = new Log4JdbcCustomFormatter();
          queryFormatter.setLoggingType(LoggingType.MULTI_LINE);
          log4jdbResources.setLogFormatter(queryFormatter);
          return log4jdbResources;
      }
}

