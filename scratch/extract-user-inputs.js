const fs = require('fs');
const readline = require('readline');
const path = require('path');

const transcriptPath = 'C:\\Users\\Ayush Kumar\\.gemini\\antigravity\\brain\\5351a392-c5c9-4760-8d5a-ad35990f3e11\\.system_generated\\logs\\transcript_full.jsonl';

async function extract() {
  const fileStream = fs.createReadStream(transcriptPath);
  const rl = readline.createInterface({
    input: fileStream,
    crlfDelay: Infinity
  });

  let index = 0;
  for await (const line of rl) {
    index++;
    if (!line.trim()) continue;
    try {
      const obj = JSON.parse(line);
      if (obj.type === 'USER_INPUT' && obj.content.includes("senior backend and frontend engineer")) {
        console.log(`\n--- USER INPUT #${index} ---`);
        console.log(obj.content);
      }
    } catch (e) {
      // ignore
    }
  }
}

extract();
