const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');

const { badRequest } = require('./errors');

const dir = path.join(__dirname, 'uploads');
fs.mkdirSync(dir, { recursive: true });


async function save(photo, mimeType) {
  var extension;
  if (mimeType === 'image/jpeg')
    extension = '.jpg';
  else if (mimeType === 'image/png')
    extension = '.png';
  else
    throw badRequest('INVALID_PHOTO_TYPE', 'Photo has to be a JPEG or PNG image.');

  const image = Buffer.from(photo, 'base64');
  // check the size
  if (image.length > 5 * 1024 * 1024)
    throw badRequest('PHOTO_TOO_LARGE', 'Photo has to be under 5 mb');

  // random file name
  const filename = crypto.randomUUID() + extension;

  // save to the dics
  await fs.promises.writeFile(path.join(dir, filename), image);

  // return so that the db would know what to save
  return filename;
}

function open(filename) {
  const imagePath = path.join(dir, path.basename(filename));



  if (!fs.existsSync(imagePath)) return null;

  return {
    type: filename.endsWith('.jpg') ? 'image/jpeg' : 'image/png',
    stream: fs.createReadStream(imagePath),
  };
}


module.exports = { save, open };
