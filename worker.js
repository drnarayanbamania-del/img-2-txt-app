// Static-only Worker for the "BAMANIA'S WRITING TO TEXT" download page.
// Serves the uploaded asset bundle; the page has no API and no storage.

export default {
  async fetch(request, env) {
    return env.ASSETS.fetch(request);
  },
};
