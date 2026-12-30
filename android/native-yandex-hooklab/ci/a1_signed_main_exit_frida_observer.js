/*
 * Passive-only runtime witness for the publisher-signed original Yandex app.
 * Every intercepted method delegates exactly once to its original overload.
 * No return values are changed; no signature, DRM, auth or process guard is
 * suppressed. Only bounded integer/boolean event metadata is emitted.
 */
'use strict';

const javaBridgeDefined = (typeof Java !== 'undefined');
const javaAvailableAtAttach = javaBridgeDefined && !!Java.available;
const javaPerformNowAvailable = javaBridgeDefined &&
  (typeof Java.performNow === 'function');
send({ type: 'observer_script_loaded',
       java_bridge_defined: javaBridgeDefined,
       java_available: javaAvailableAtAttach,
       java_perform_now_available: javaPerformNowAvailable,
       pointer_size: Process.pointerSize,
       libart_loaded: Process.findModuleByName('libart.so') !== null });
if (!javaBridgeDefined) {
  send({ type: 'observer_java_unavailable' });
} else {
  send({ type: 'java_perform_invocation',
         mode: javaPerformNowAvailable ? 'NOW' : 'ASYNC' });
  const installHooks = function () {
  send({ type: 'java_perform_enter' });
  const events = [];
  const activeModeByTid = Object.create(null);
  const modeByObject = Object.create(null);
  const Process = Java.use('android.os.Process');
  const System = Java.use('java.lang.System');

  function modeForCurrentThread() {
    const tid = String(Process.myTid());
    return Object.prototype.hasOwnProperty.call(activeModeByTid, tid)
      ? activeModeByTid[tid] : 'UNKNOWN';
  }

  function install(name, body) {
    try {
      body();
      events.push(name + ':OK');
    } catch (_) {
      events.push(name + ':UNAVAILABLE');
    }
  }

  install('XX0', function () {
    const Xx0 = Java.use('xx0');
    const init = Xx0.$init.overload('android.content.Context', 'int');
    init.implementation = function (context, mode) {
      const result = init.call(this, context, mode);
      const key = String(System.identityHashCode(this));
      modeByObject[key] = Number(mode);
      send({ type: 'xx0_ctor', mode: Number(mode) });
      return result;
    };

    const run = Xx0.run.overload();
    run.implementation = function () {
      const key = String(System.identityHashCode(this));
      const mode = Object.prototype.hasOwnProperty.call(modeByObject, key)
        ? modeByObject[key] : 'UNKNOWN';
      const tid = String(Process.myTid());
      const previous = activeModeByTid[tid];
      activeModeByTid[tid] = mode;
      send({ type: 'xx0_run_enter', mode: mode });
      try {
        return run.call(this);
      } finally {
        send({ type: 'xx0_run_exit', mode: mode });
        if (previous === undefined) delete activeModeByTid[tid];
        else activeModeByTid[tid] = previous;
      }
    };
  });

  install('PREFIX', function () {
    const KotlinStrings = Java.use('kotlin.text.c');
    const startsWith = KotlinStrings.r.overload(
      'java.lang.String', 'java.lang.String', 'boolean');
    startsWith.implementation = function (value, prefix, ignoreCase) {
      const result = startsWith.call(this, value, prefix, ignoreCase);
      const mode = modeForCurrentThread();
      if (mode !== 'UNKNOWN') {
        send({ type: 'prefix_guard', mode: mode, result: !!result });
      }
      return result;
    };
  });

  install('RUNNING_PROCESSES', function () {
    const ActivityManager = Java.use('android.app.ActivityManager');
    const getRunning = ActivityManager.getRunningAppProcesses.overload();
    getRunning.implementation = function () {
      const result = getRunning.call(this);
      const mode = modeForCurrentThread();
      if (mode !== 'UNKNOWN') {
        let total = 0;
        let selfPidPresent = false;
        let packagePrefixMatches = 0;
        const pid = Process.myPid();
        if (result !== null) {
          total = result.size();
          for (let i = 0; i < total; i++) {
            const info = result.get(i);
            if (Number(info.pid.value) === Number(pid)) selfPidPresent = true;
            const name = String(info.processName.value);
            if (name.indexOf('ru.yandex.music') === 0) packagePrefixMatches++;
          }
        }
        send({
          type: 'running_processes',
          mode: mode,
          total: total,
          self_pid_present: selfPidPresent,
          package_prefix_matches: packagePrefixMatches
        });
      }
      return result;
    };
  });

  install('SYSTEM_EXIT', function () {
    const exit = System.exit.overload('int');
    exit.implementation = function (status) {
      send({ type: 'system_exit', status: Number(status),
             mode: modeForCurrentThread() });
      return exit.call(this, status);
    };
  });

  install('PROCESS_KILL', function () {
    const kill = Process.killProcess.overload('int');
    kill.implementation = function (pid) {
      send({ type: 'kill_process', self_pid: Number(pid) === Number(Process.myPid()),
             mode: modeForCurrentThread() });
      return kill.call(this, pid);
    };
  });

  install('RUNTIME_EXIT', function () {
    const Runtime = Java.use('java.lang.Runtime');
    const exit = Runtime.exit.overload('int');
    exit.implementation = function (status) {
      send({ type: 'runtime_exit', status: Number(status),
             mode: modeForCurrentThread() });
      return exit.call(this, status);
    };
  });

  send({ type: 'observer_ready', hooks: events });
  };
  // Hook application classes only after Android has installed the app
  // class loader. performNow binds the boot runtime immediately and may
  // fail to resolve xx0 even when Java.available is true.
  Java.perform(installHooks);
}
