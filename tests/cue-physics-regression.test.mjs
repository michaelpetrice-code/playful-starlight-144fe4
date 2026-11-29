import test from 'node:test';
import assert from 'node:assert/strict';
import {readFile} from 'node:fs/promises';
// The static site has no package.json; load the standalone ES module explicitly.
const source=await readFile(new URL('../cue-physics-v94.js',import.meta.url),'utf8');
const {simulateShot,judgeEightBall,judgeSnooker}=await import('data:text/javascript;base64,'+Buffer.from(source).toString('base64'));
const white={n:0,x:215,y:240,live:true};
test('side spin independently changes trajectory',()=>{
 const straight=simulateShot([white],{angle:0,power:5});
 const side=simulateShot([white],{angle:0,power:5,side:1});
 assert.ok(straight.stopped&&side.stopped);
 assert.ok(Math.abs(side.balls[0].y-straight.balls[0].y)>1);
});
test('collision records first contact and transfers momentum',()=>{
 const result=simulateShot([white,{n:1,x:280,y:240,live:true}],{angle:0,power:5});
 assert.equal(result.firstHit,1);
 assert.ok(result.balls[1].x>280);
 assert.ok(result.stopped);
});
test('deterministic replay and final frame match',()=>{
 const input=[white,{n:1,x:280,y:240,live:true}];
 const shot={angle:0,power:8,side:.3};
 const a=simulateShot(input,shot),b=simulateShot(input,shot);
 assert.deepEqual(a,b);
 assert.deepEqual(a.frames.at(-1),a.balls.map(b=>({x:+b.x.toFixed(3),y:+b.y.toFixed(3),live:b.live})));
 assert.equal(input[0].x,215);
});
test('reject invalid shot parameters',()=>{
 for(const power of [-1,21,NaN,Infinity])assert.throws(()=>simulateShot([white],{angle:0,power}));
});
test('early eight loses; legal eight wins',()=>{
 assert.equal(judgeEightBall({firstHit:1,potted:[8],group:'solids',ownRemaining:1}).shooterWins,false);
 assert.equal(judgeEightBall({firstHit:8,potted:[8],group:'solids',ownRemaining:0}).shooterWins,true);
});
test('snooker wrong colour incurs penalty',()=>{
 assert.equal(judgeSnooker({phase:'red',firstHit:7,potted:[7]}).penalty,7);
 assert.equal(judgeSnooker({phase:'red',firstHit:1,potted:[1]}).points,1);
});
