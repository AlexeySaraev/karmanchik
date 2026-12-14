const fs = require('node:fs');
const path = require('node:path');
const read = name => fs.readFileSync(path.join(__dirname, name), 'utf8');
const out = read('page.html').replace('/*CORE*/', () => read('core.js')).replace('/*ART*/', () => read('art.json'));
const destination = path.join(__dirname, 'dist/index.html');
fs.mkdirSync(path.dirname(destination), { recursive: true });
fs.writeFileSync(destination, out);
