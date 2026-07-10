#include <cstdio>
#include <algorithm>
using namespace std;
int main(){
    int N;
    scanf("%d",&N);
    int m1,m2;
    scanf("%d%d",&m1,&m2);
    int primes[100],exp_[100],pc=0;
    int x=m1;
    for(int i=2;(long long)i*i<=x;i++){
        if(x%i==0){
            int c=0;
            while(x%i==0){x/=i;c++;}
            primes[pc]=i;exp_[pc]=c;pc++;
        }
    }
    if(x>1){primes[pc]=x;exp_[pc]=1;pc++;}
    int ans=2000000000;
    for(int i=0;i<N;i++){
        long long S;
        scanf("%lld",&S);
        int need=0;bool ok=true;
        for(int j=0;j<pc;j++){
            long long s=S;int b=0;
            while(s%primes[j]==0){s/=primes[j];b++;}
            if(b==0){ok=false;break;}
            long long req=(long long)exp_[j]*m2;
            int t=(int)((req+b-1)/b);
            if(t>need)need=t;
        }
        if(ok){
            if(m1==1)need=0;
            if(need<ans)ans=need;
        }
    }
    if(ans==2000000000)printf("-1\n");else printf("%d\n",ans);
    return 0;
}
