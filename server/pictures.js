const fs = require('node:fs');
const path = require('node:path');
const crypto = require('node:crypto');

const { badRequest } = require('./errors');

const dir = path.join(__dirname, 'uploads');
fs.mkdirSync(dir, { recursive: true });

async function save(photo, mimeType) {
  if (mimeType !== 'image/jpeg' && mimeType !== 'image/png') {
    throw badRequest('INVALID_PHOTO_TYPE', 'Photo has to be a JPEG or PNG image.');
  }

  const image = Buffer.from(photo, 'base64');

  var extension = ""

  // check the size
  if (image.length > 5 * 1024 * 1024)
    throw badRequest('PHOTO_TOO_LARGE', 'Photo has to be under 5 mb');

  // check for PNG and JPG signatures to verify the correct type
  if (image.toString('hex', 0, 3) !== 'ffd8ff') {
      extension = '.jpg'
  }
  else if (image.toString('hex', 0, 8) !== '89504e470d0a1a0a') {
    extension = '.png'
  } else {
    throw badRequest('INVALID_PHOTO_TYPE', 'Only PNG and JPEG images are supported')
  }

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
