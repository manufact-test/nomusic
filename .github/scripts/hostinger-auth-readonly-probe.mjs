const origin = 'https://darkred-camel-588676.hostingersite.com';
const timeout = AbortSignal.timeout(12000);
const get = async (path) => {
  try {
    const response = await fetch(origin + path, {
      method: 'GET', redirect: 'manual', cache: 'no-store', signal: timeout,
      headers: { Accept: 'application/json', 'Cache-Control': 'no-store' }
    });
    let body = null;
    if (response.headers.get('content-type')?.startsWith('application/json')) {
      const text = await response.text();
      if (text.length <= 16384) { try { body = JSON.parse(text); } catch {} }
    } else await response.body?.cancel();
    return { status: response.status, body };
  } catch (error) { return { status: 0, error: error?.name === 'TimeoutError' ? 'timeout' : 'transport_error' }; }
};
const [config, authMe, health] = await Promise.all([
  get('/api/v1/config'), get('/api/v1/auth/me'), get('/api/v1/health')
]);
const result = {
  origin: 'legacy-hostinger',
  health_status: health.status,
  config_status: config.status,
  auth_feature: config.body?.features?.auth ?? null,
  replacements_feature: config.body?.features?.replacements ?? null,
  upload_enabled: config.body?.upload_enabled ?? null,
  anonymous_auth_me_status: authMe.status,
  anonymous_auth_me_error: authMe.body?.error ?? null
};
console.log(JSON.stringify(result, null, 2));
if (health.status !== 200 || config.status !== 200 || ![401,404].includes(authMe.status)) process.exitCode = 1;