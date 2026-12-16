package com.portfolio.health;
import org.springframework.batch.core.*;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.item.database.JdbcPagingItemReader;
import org.springframework.batch.item.database.builder.JdbcPagingItemReaderBuilder;
import org.springframework.batch.item.database.Order;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import javax.sql.DataSource;
import java.util.Map;
import java.math.BigDecimal;
@Configuration public class BatchConfig {
 public record Claim(long rowId,String id,String member,String date,String amount){}
 @Bean @StepScope JdbcPagingItemReader<Claim> reader(DataSource ds,@Value("#{jobParameters['upload']}") Long upload){return new JdbcPagingItemReaderBuilder<Claim>().name("claimReader").dataSource(ds).selectClause("select row_id,claim_id,member_id,service_date,amount").fromClause("from claim_row").whereClause("where upload_id = :upload").parameterValues(Map.of("upload",upload)).sortKeys(Map.of("row_id",Order.ASCENDING)).pageSize(100).rowMapper((rs,n)->new Claim(rs.getLong(1),rs.getString(2),rs.getString(3),rs.getString(4),rs.getString(5))).build();}
 @Bean Step validateStep(JobRepository repo,PlatformTransactionManager tx,JdbcPagingItemReader<Claim> reader,JdbcTemplate db){return new StepBuilder("validate",repo).<Claim,Claim>chunk(100,tx).reader(reader).writer(chunk->{for(var c:chunk){var limit=db.queryForObject("select u.amount_limit from upload u join claim_row r on r.upload_id=u.id where r.row_id=?",BigDecimal.class,c.rowId());var errors=Rules.validate(c.id(),c.member(),c.date(),c.amount(),limit);if(Boolean.TRUE.equals(db.queryForObject("select exists(select 1 from claim_row a join claim_row b on a.upload_id=b.upload_id and a.claim_id=b.claim_id where b.row_id=? and a.row_id<b.row_id)",Boolean.class,c.rowId())))errors.add("DUPLICATE_CLAIM");db.update("update claim_row set status=?,errors=? where row_id=?",errors.isEmpty()?"VALID":"INVALID",String.join(",",errors),c.rowId());}}).build();}
 @Bean Job validationJob(JobRepository repo,Step validateStep){return new JobBuilder("validationJob",repo).start(validateStep).build();}
}
