import { spawnSync } from 'node:child_process';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';

const isWindows = process.platform === 'win32';
const rootDir = process.cwd();
const CLI_BUILD_PROP = '-Doutput.build.dir=target-cli';

function getJavaMajorVersion(javaHome) {
  if (!javaHome) return 0;
  const javaBin = path.join(javaHome, 'bin', isWindows ? 'java.exe' : 'java');
  if (!fs.existsSync(javaBin)) return 0;

  const releaseFile = path.join(javaHome, 'release');
  if (fs.existsSync(releaseFile)) {
    const content = fs.readFileSync(releaseFile, 'utf8');
    const match = content.match(/JAVA_VERSION="(\d+)(?:\.\d+)?/);
    if (match) return Number.parseInt(match[1], 10);
  }

  const res = spawnSync(javaBin, ['-version'], { encoding: 'utf8' });
  const output = `${res.stdout ?? ''}\n${res.stderr ?? ''}`;
  const match = output.match(/version\s+"(\d+)(?:\.\d+)?/);
  return match ? Number.parseInt(match[1], 10) : 0;
}

function findJdk21Home() {
  if (getJavaMajorVersion(process.env.JAVA_HOME) >= 21) {
    return process.env.JAVA_HOME;
  }

  const home = os.homedir();
  const candidates = [
    path.join(home, '.jdks'),
    path.join(home, '.sdkman', 'candidates', 'java'),
    'C:\\Program Files\\Java',
    'C:\\Program Files\\Eclipse Adoptium',
    'C:\\Program Files\\Microsoft',
    '/Library/Java/JavaVirtualMachines',
    '/usr/lib/jvm',
  ];

  for (const base of candidates) {
    if (!fs.existsSync(base)) continue;
    let entries = [];
    try {
      entries = fs.readdirSync(base, { withFileTypes: true });
    } catch {
      continue;
    }

    const sorted = entries
      .filter((e) => e.isDirectory())
      .map((e) => e.name)
      .sort()
      .reverse();

    for (const name of sorted) {
      const direct = path.join(base, name);
      const macContents = path.join(direct, 'Contents', 'Home');
      const candidate = fs.existsSync(macContents) ? macContents : direct;
      if (getJavaMajorVersion(candidate) >= 21) {
        return candidate;
      }
    }
  }

  return process.env.JAVA_HOME;
}

function buildEnv() {
  const env = { ...process.env };
  const jdkHome = findJdk21Home();
  if (jdkHome) {
    env.JAVA_HOME = jdkHome;
    env.PATH = `${path.join(jdkHome, 'bin')}${path.delimiter}${env.PATH ?? ''}`;
  }
  return env;
}

function spawnChecked(cmd, args, env) {
  if (isWindows && cmd.endsWith('.cmd')) {
    return spawnSync('cmd.exe', ['/d', '/s', '/c', cmd, ...args], {
      cwd: rootDir,
      env,
      stdio: 'inherit',
    });
  }
  return spawnSync(cmd, args, {
    cwd: rootDir,
    env,
    stdio: 'inherit',
  });
}

function runCommand(cmd, args, env) {
  const result = spawnChecked(cmd, args, env);
  process.exit(result.status ?? 1);
}

function runMaven(args, env) {
  const wrapper = path.join(rootDir, isWindows ? 'mvnw.cmd' : 'mvnw');
  const cmd = fs.existsSync(wrapper) ? wrapper : isWindows ? 'mvn.cmd' : 'mvn';
  const result = spawnChecked(cmd, [CLI_BUILD_PROP, ...args], env);
  if ((result.status ?? 1) !== 0) {
    process.exit(result.status ?? 1);
  }
}

const task = process.argv[2];
const env = buildEnv();

switch (task) {
  case 'dev':
    runMaven(['-q', 'compile', 'exec:java'], env);
    break;
  case 'build':
    runMaven(['package'], env);
    break;
  case 'start': {
    const jarPath = path.join(rootDir, 'target-cli', 'helidon-template.jar');
    if (!fs.existsSync(jarPath)) {
      runMaven(['package', '-DskipTests'], env);
    }
    const javaBin = env.JAVA_HOME
      ? path.join(env.JAVA_HOME, 'bin', isWindows ? 'java.exe' : 'java')
      : 'java';
    runCommand(javaBin, ['-jar', jarPath], env);
    break;
  }
  case 'type-check':
    runMaven(['test-compile'], env);
    break;
  case 'lint':
    runMaven(['spotless:check', 'checkstyle:check'], env);
    break;
  case 'format':
    runMaven(['spotless:apply'], env);
    break;
  case 'prepare': {
    if (fs.existsSync(path.join(rootDir, '.git'))) {
      const huskyBin = path.join(
        rootDir,
        'node_modules',
        '.bin',
        isWindows ? 'husky.cmd' : 'husky',
      );
      if (fs.existsSync(huskyBin)) {
        runCommand(huskyBin, [], env);
      }
    }
    break;
  }
  default:
    console.error(`Unknown task: ${task ?? '(none)'}`);
    process.exit(1);
}
