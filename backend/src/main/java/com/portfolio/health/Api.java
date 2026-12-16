package com.portfolio.health;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.batch.core.*;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.explore.JobExplorer;
import org.springframework.beans.factory.annotation.Qualifier;
import java.util.*;
import java.util.concurrent.*;
import java.math.BigDecimal;
import java.security.Principal;
import java.nio.charset.StandardCharsets;
@RestController @RequestMapping("/api") public class Api {
 private final JdbcTemplate db; private final TransactionTemplate tx; private final JobLauncher launcher; private final Job job; private final JobExplorer explorer;
 private final ExecutorService executor=Executors.newFixedThreadPool(2);
 public Api(JdbcTemplate db,TransactionTemplate tx,JobLauncher launcher,@Qualifier("validationJob") Job job,JobExplorer explorer){this.db=db;this.tx=tx;this.launcher=launcher;this.job=job;this.explorer=explorer;}
 @jakarta.annotation.PreDestroy void shutdown(){executor.shutdown();}
 @PostMapping("/uploads") @ResponseStatus(HttpStatus.ACCEPTED) public Map<String,Object> upload(@RequestParam MultipartFile file,@RequestParam(defaultValue="100000") BigDecimal limit,Principal user)throws Exception{
 if(limit.signum()<=0 || limit.compareTo(new BigDecimal("100000000"))>0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid limit");
 var lines=new String(file.getBytes(),StandardCharsets.UTF_8).lines().toList();
 if(lines.size()<2 || lines.size()>10001 || !lines.getFirst().equals("claim_id,member_id,service_date,amount"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Expected header and 1-10000 rows");
 var rows=new ArrayList<String[]>();for(var line:lines.subList(1,lines.size())){var a=line.split(",",-1);if(a.length!=4 || Arrays.stream(a).anyMatch(v->v.length()>100 || v.contains("\"")))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only simple unquoted four-column CSV supported");rows.add(a);}
 Long id=tx.execute(s->{Long key=db.queryForObject("insert into upload(filename,amount_limit,status) values(?,?,'QUEUED') returning id",Long.class,Objects.toString(file.getOriginalFilename(),"claims.csv"),limit);db.batchUpdate("insert into claim_row(upload_id,claim_id,member_id,service_date,amount) values(?,?,?,?,?)",rows,100,(ps,a)->{ps.setLong(1,key);for(int i=0;i<4;i++)ps.setString(i+2,a[i]);});audit(key,user.getName(),"UPLOAD");return key;});submit(id);return Map.of("id",id,"status","QUEUED");}
 private void audit(long id,String user,String action){db.update("insert into audit(upload_id,actor,action) values(?,?,?)",id,user,action);}
 private void submit(long id){executor.submit(()->{try{db.update("update upload set status='RUNNING' where id=?",id);var execution=launcher.run(job,new JobParametersBuilder().addLong("upload",id).toJobParameters());db.update("update upload set status=? where id=?",execution.getStatus().name(),id);}catch(Exception e){db.update("update upload set status='FAILED' where id=?",id);}});}
 @PostMapping("/uploads/{id}/restart") public Map<String,Object> restart(@PathVariable long id,Principal user){int n=db.update("update upload set status='QUEUED' where id=? and status='FAILED'",id);if(n!=1)throw new ResponseStatusException(HttpStatus.CONFLICT,"Only failed uploads can restart");audit(id,user.getName(),"RESTART");submit(id);return Map.of("id",id);}
 @GetMapping("/uploads") public List<Map<String,Object>> uploads(){return db.queryForList("select u.*,count(r.row_id) total,count(*) filter(where r.status='VALID') valid,count(*) filter(where r.status='INVALID') invalid from upload u left join claim_row r on r.upload_id=u.id group by u.id order by u.id desc limit 100");}
 @GetMapping("/uploads/{id}/rows") public List<Map<String,Object>> rows(@PathVariable long id,@RequestParam(defaultValue="ALL") String status,@RequestParam(defaultValue="0") int page){return db.queryForList("select * from claim_row where upload_id=? and (?='ALL' or status=?) order by row_id limit 50 offset ?",id,status,status,Math.max(0L,page)*50);}
 @GetMapping("/uploads/{id}/audit") public List<Map<String,Object>> audit(@PathVariable long id){return db.queryForList("select * from audit where upload_id=? order by id desc",id);}
 @PostMapping("/rows/{id}/review") public Map<String,Object> review(@PathVariable long id,Principal user){tx.executeWithoutResult(s->{var ids=db.queryForList("update claim_row set reviewed=true where row_id=? and status='INVALID' returning upload_id",Long.class,id);if(ids.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND);audit(ids.getFirst(),user.getName(),"REVIEW_ROW_"+id);});return Map.of("reviewed",true);}
}
