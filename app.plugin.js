// Optional Expo config plugin: `plugins: [["react-native-m3ekit", { "extendedIcons": true }]]`.
// Bare React Native apps set `m3eExtendedIcons=true` in android/gradle.properties instead.
// Resolved from the app, so this package does not depend on Expo.
const { withGradleProperties } = require(require.resolve('expo/config-plugins', { paths: [process.cwd()] }));

const KEY = 'm3eExtendedIcons';

module.exports = function withM3E(config, { extendedIcons = false } = {}) {
  return withGradleProperties(config, (c) => {
    c.modResults = c.modResults.filter((item) => !(item.type === 'property' && item.key === KEY));
    if (extendedIcons) c.modResults.push({ type: 'property', key: KEY, value: 'true' });
    return c;
  });
};
