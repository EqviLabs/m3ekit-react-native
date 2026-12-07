// Autolinking for the React Native CLI (bare apps). Expo apps pick these up too.
module.exports = {
  dependency: {
    platforms: {
      android: {
        packageImportPath: 'import com.m3e.M3EPackage;',
        packageInstance: 'new M3EPackage()',
      },
    },
  },
};
