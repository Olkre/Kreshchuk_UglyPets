const fs = require('node:fs');
const path = require('node:path');

const { badRequest } = require('./errors');

const dir = path.join(__dirname, 'uploads');
fs.mkdirSync(dir, { recursive: true });


async function save(petId, photo, mimeType) {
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


  // save to the dics
  await fs.promises.writeFile(path.join(dir, `${petId}${extension}`), image);
}

function open(petId) {
  // check if jpg image exists
  const jpg = path.join(dir, `${petId}.jpg`);
  if (fs.existsSync(jpg))
    return { type: 'image/jpeg', stream: fs.createReadStream(jpg) };

  // check if pmg image exists
  const png = path.join(dir, `${petId}.png`);
  if (fs.existsSync(png))
    return { type: 'image/png', stream: fs.createReadStream(png) };

  return null;
}

module.exports = { save, open };
