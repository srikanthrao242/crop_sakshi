const fs = require('fs');
const path = require('path');

const toSequence = value => {
  if (!/^[1-9][0-9]{0,3}(\.[0-9]{1,2}){0,2}$/.test(value)) {
    throw new Error(
      'Build number must be a positive integer (1-9999) or a version such as 353.10.2 (four/two/two digits maximum).',
    );
  }
  const [major, minor = 0, patch = 0] = value.split('.').map(Number);
  return major * 10000 + minor * 100 + patch;
};

const nextBuildNumber = (previous = '', requested = '', now = Date.now()) => {
  const last = previous ? toSequence(previous) : 0;
  const timed = 10000 + Math.floor((now - Date.UTC(2020, 0, 1)) / 60000);
  const sequence = requested
    ? toSequence(requested)
    : Math.max(timed, last + 1);
  if (sequence <= last)
    throw new Error(
      `Build number must be newer than the last local build (${previous}). Use --archive to retry an existing archive.`,
    );
  if (sequence < 10000 || sequence > 99999999)
    throw new Error(
      'Automatic build number is outside the supported range. Check the system clock.',
    );
  return (
    requested ||
    `${Math.floor(sequence / 10000)}.${Math.floor(sequence / 100) % 100}.${
      sequence % 100
    }`
  );
};

const reserveBuildNumber = (statePath, requested = '', dryRun = false) => {
  const lockPath = `${statePath}.lock`;
  if (!dryRun) {
    fs.mkdirSync(path.dirname(statePath), { recursive: true });
    try {
      fs.mkdirSync(lockPath);
    } catch (error) {
      if (error.code === 'EEXIST')
        throw new Error(
          `Build numbering is locked: ${lockPath}. Another run may be reserving a number.`,
        );
      throw error;
    }
  }
  try {
    let previous = '';
    try {
      previous = fs.readFileSync(statePath, 'utf8').trim();
    } catch (error) {
      if (error.code !== 'ENOENT') throw error;
    }
    const number = nextBuildNumber(previous, requested);
    if (!dryRun) {
      const pendingPath = `${statePath}.pending`;
      fs.writeFileSync(pendingPath, `${number}\n`);
      fs.renameSync(pendingPath, statePath);
    }
    return number;
  } finally {
    if (!dryRun) fs.rmdirSync(lockPath);
  }
};

if (require.main === module) {
  try {
    process.stdout.write(
      reserveBuildNumber(
        process.argv[2],
        process.argv[3] || '',
        process.argv[4] === 'true',
      ),
    );
  } catch (error) {
    process.stderr.write(`Error: ${error.message}\n`);
    process.exitCode = 1;
  }
}

module.exports = { nextBuildNumber, reserveBuildNumber };
