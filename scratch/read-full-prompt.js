const fs = require('fs');
const readline = require('readline');

const transcriptPath = 'C:\\Users\\Ayush Kumar\\.gemini\\antigravity\\brain\\5351a392-c5c9-4760-8d5a-ad35990f3e11\\.system_generated\\logs\\transcript_full.jsonl';
const outputPath = 'C:\\Users\\Ayush Kumar\\.gemini\\antigravity\\brain\\5351a392-c5c9-4760-8d5a-ad35990f3e11\\scratch\\full-prompt.txt';

async function extract() {
  const fileStream = fs.createReadStream(transcriptPath);
  const rl = readline.createInterface({
    input: fileStream,
    crlfDelay: Infinity
  });

  for await (const line of rl) {
    if (!line.trim()) continue;
    try {
      const obj = JSON.parse(line);
      if (obj.type === 'USER_INPUT' && obj.content.includes("senior backend and frontend engineer")) {
        fs.writeFileSync(outputPath, obj.content, 'utf8');
        console.log('Saved full prompt to:', outputPath);
        break;
      }
    } catch (e) {
      // ignore
    }
  }
}

extract();
