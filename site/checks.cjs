// Run from site with node checks.cjs
const fs=require('node:fs'),assert=require('node:assert/strict'),vm=require('node:vm');
const source=fs.readFileSync('app.js','utf8');
const html=fs.readFileSync('index.html','utf8');
const worker=fs.readFileSync('sw.js','utf8');
for(const path of JSON.parse(worker.match(/CORE_ASSETS = (\[[^;]+\])/)[1])) assert(fs.existsSync(path),path);
for(const match of html.matchAll(/data-(?:go|page)="(\w+)"/g))assert(html.includes('id="page-'+match[1]+'"'));
const fn=name=>source.match(new RegExp('  function '+name+'\\([^]*?\\n  }'))[0];
const ctx={mode:'focus',running:true,endAt:Date.now()-60000,duration:25,remaining:0,interval:null,
 clearInterval, intent:{value:"Math"},persistTimer(){},paintTimer(){},updateDashboard(){},afterSession(){},
 read:()=>ctx.state,save:patch=>Object.assign(ctx.state,patch),state:{},blocked:['Instagram'],activeRules:()=>[], $:()=>({checked:true})};
ctx.state.timerEndAt=ctx.endAt;
vm.createContext(ctx);
vm.runInContext(['activeAt','finishTimer','tickTimer','reason','usage'].map(fn).join('\n'),ctx);
const rule={days:'1',start:'22:00',end:'06:00'};
for(const [day,hour,expected] of [[1,21,false],[1,22,true],[2,5,true],[2,6,false],[2,23,false]])
 assert.equal(ctx.activeAt(rule,new Date(2024,0,day,hour)),expected);
assert.equal(ctx.reason("Instagram"),"Paused");
const deadline=ctx.endAt;
ctx.tickTimer();ctx.tickTimer();
assert.equal(ctx.state.previewSessions.length,1);
assert.equal(ctx.state.previewSessions[0].completedAt,deadline);
assert.equal(ctx.reason("Instagram"),"Open ↗");
Object.assign(ctx.state,{limits:{Instagram:1},launchDay:new Date().toDateString(),launches:{Instagram:1}});
assert.equal(ctx.reason("Instagram"),"Daily limit");
ctx.state.launchDay="yesterday";
assert.equal(ctx.reason("Instagram"),"Open ↗");
console.log("Offline assets, navigation, overnight windows, focus recovery and launch limits passed");
