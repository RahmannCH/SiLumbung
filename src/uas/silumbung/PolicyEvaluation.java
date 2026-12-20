package uas.silumbung;
import java.time.LocalDate;
/** Independent scenario; no application state is mutated. */
final class PolicyEvaluation {
    record Result(long delivered,long expired){}
    static Result run(FoodBatch[] input,LocalDate[] days,int[] demand,boolean fefo){
        if(input==null||days==null||demand==null||days.length==0||days.length!=demand.length)throw new IllegalArgumentException("Skenario tidak valid");
        for(int j=0;j<days.length;j++)if(days[j]==null||demand[j]<0||(j>0&&days[j].isBefore(days[j-1])))throw new IllegalArgumentException("Tanggal atau demand tidak valid");
        for(var b:input)if(b==null||!b.product.equals(input[0].product))throw new IllegalArgumentException("Evaluasi satu SKU");
        int[] remaining=new int[input.length];for(int i=0;i<input.length;i++)remaining[i]=input[i].qty;long delivered=0;
        for(int day=0;day<days.length;day++){
            long available=0;for(int i=0;i<input.length;i++)if(input[i].eligible(days[day]))available+=remaining[i];if(available<demand[day])continue;
            int need=demand[day];while(need>0){int best=-1;for(int i=0;i<input.length;i++)if(remaining[i]>0&&input[i].eligible(days[day])&&(best<0||(fefo?FoodMinHeap.compare(input[i],input[best])<0:input[i].seq<input[best].seq)))best=i;int take=Math.min(need,remaining[best]);remaining[best]-=take;need-=take;delivered+=take;}
        }
        long expired=0;for(int i=0;i<input.length;i++)if(!input[i].expiry.isAfter(days[days.length-1]))expired+=remaining[i];return new Result(delivered,expired);
    }
    static String demo(LocalDate d){var a=new FoodBatch("X","D010","BERAS",10,d.minusDays(5),d.plusDays(10),true,1);var b=new FoodBatch("Y","D010","BERAS",10,d.minusDays(1),d.plusDays(2),true,2);var in=new FoodBatch[]{a,b};var dates=new LocalDate[]{d,d.plusDays(3)};var demands=new int[]{10,10};var f=run(in,dates,demands,false);var e=run(in,dates,demands,true);return "Skenario 2 batch x 10; permintaan 10 pada hari 0 dan 3\nFIFO: tersalur "+f.delivered+", kedaluwarsa "+f.expired+"\nFEFO: tersalur "+e.delivered+", kedaluwarsa "+e.expired;}
}
