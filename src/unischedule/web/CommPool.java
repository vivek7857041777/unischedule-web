package unischedule.web;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayDeque;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/** Small, exclusive, bounded pool for communication requests only. No credentials or user data stored here. */
final class CommPool {
 @FunctionalInterface interface Factory { Connection open() throws SQLException; }
 private record Idle(Connection connection,long since){}
 private final Factory factory;
 private final Semaphore permits;
 private final ArrayDeque<Idle> idle=new ArrayDeque<>();
 CommPool(Factory factory,int max){this.factory=factory;this.permits=new Semaphore(max,true);}
 Lease acquire()throws SQLException{
  try{if(!permits.tryAcquire(3,TimeUnit.SECONDS))throw new SQLException("Communication busy");}
  catch(InterruptedException e){Thread.currentThread().interrupt();throw new SQLException("Interrupted",e);}
  Connection c=null;
  try{
   for(;;){Idle item;synchronized(idle){item=idle.pollFirst();}if(item==null)break;
    c=item.connection();long age=System.nanoTime()-item.since();
    try{if(!c.isClosed()&&(age<TimeUnit.SECONDS.toNanos(10)||c.isValid(2)))return new Lease(c);}catch(SQLException ignored){}
    close(c);c=null;
   }
   c=factory.open();return new Lease(c);
  }catch(SQLException|RuntimeException e){close(c);permits.release();throw e;}
 }
 void sweep(){synchronized(idle){while(!idle.isEmpty()&&System.nanoTime()-idle.peekFirst().since()>TimeUnit.SECONDS.toNanos(60))close(idle.removeFirst().connection());}}
 private static void close(Connection c){if(c!=null)try{c.close();}catch(SQLException ignored){}}
 final class Lease implements AutoCloseable{
  private Connection c;private boolean bad;
  private Lease(Connection c){this.c=c;}
  Connection connection(){if(c==null)throw new IllegalStateException("Lease closed");return c;}
  void invalidate(){bad=true;}
  public void close(){Connection v=c;if(v==null)return;c=null;
   try{if(bad||v.isClosed()||!v.getAutoCommit())CommPool.close(v);else synchronized(idle){idle.addLast(new Idle(v,System.nanoTime()));}}
   catch(SQLException e){CommPool.close(v);}finally{permits.release();}
  }
 }
}
