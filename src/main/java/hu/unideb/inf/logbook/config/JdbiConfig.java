package hu.unideb.inf.logbook.config;

import hu.unideb.inf.logbook.dao.ServiceRecordDao;
import hu.unideb.inf.logbook.dao.UserDao;
import hu.unideb.inf.logbook.dao.VehicleDao;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.TransactionAwareDataSourceProxy;

import javax.sql.DataSource;

@Configuration
public class JdbiConfig {

    // The proxy makes JDBI use the connection of the current Spring transaction (@Transactional),
    // so multiple DAO calls in one service method commit or roll back together.
    @Bean
    public Jdbi jdbi(DataSource dataSource) {
        Jdbi jdbi = Jdbi.create(new TransactionAwareDataSourceProxy(dataSource));
        jdbi.installPlugin(new SqlObjectPlugin());
        return jdbi;
    }

    // onDemand: each method call opens a connection from the pool and closes it afterwards

    @Bean
    public VehicleDao vehicleDao(Jdbi jdbi) {
        return jdbi.onDemand(VehicleDao.class);
    }

    @Bean
    public ServiceRecordDao serviceRecordDao(Jdbi jdbi) {
        return jdbi.onDemand(ServiceRecordDao.class);
    }

    @Bean
    public UserDao userDao(Jdbi jdbi) {
        return jdbi.onDemand(UserDao.class);
    }
}
