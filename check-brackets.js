const fs = require('fs')
const code = fs.readFileSync('/sessions/nifty-dreamy-darwin/mnt/ai-platform-v1/ruoyi-ui/src/router/index.js', 'utf8')
let d = 0
for (let i = 0; i < code.length; i++) {
  const ch = code[i]
  if ('{['.indexOf(ch) >= 0) {
    d++
    if (d <= 3) console.log('OPEN  line~' + code.substring(0,i).split('\n').length + ' depth=' + d + ' char=' + ch)
  }
  if ('}]'.indexOf(ch) >= 0) {
    if (d <= 3) console.log('CLOSE line~' + code.substring(0,i).split('\n').length + ' depth=' + d + ' char=' + ch)
    d--
  }
}
console.log('final depth: ' + d)
