// Sankaku Patches: JS patch runtime.
// Runs before the app's bundle. It wraps Metro's module `define` (global.__d) so patches get each
// module's exports right after the module runs, before other modules import them.
(function () {
  var G = globalThis;
  if (G.__sankakuPatches) return;

  var SP = (G.__sankakuPatches = { hooks: [], mods: {} });

  SP.log = function (msg) {
    try {
      if (G.console) G.console.log('[SankakuPatches] ' + msg);
    } catch (e) {}
  };

  // Register fn(exports, moduleId), called for every module once it has run.
  SP.onModule = function (fn) {
    SP.hooks.push(fn);
  };

  // `name in exports` never runs lazy re-export getters, so it does not change load order.
  SP.hasAll = function (exp, names) {
    for (var i = 0; i < names.length; i++) if (!(names[i] in exp)) return false;
    return true;
  };

  // Remember the first module that exports all of `names` under `key`.
  SP.remember = function (key, names) {
    SP.onModule(function (exp) {
      if (!SP.mods[key] && SP.hasAll(exp, names)) SP.mods[key] = exp;
    });
  };

  // `default` export, only if it is a plain value (never triggers a getter).
  SP.plainDefault = function (exp) {
    var d = Object.getOwnPropertyDescriptor(exp, 'default');
    return d && 'value' in d ? d.value : undefined;
  };

  // Function name of a component, looking through React.memo / forwardRef wrappers.
  SP.componentName = function (c) {
    if (!c) return null;
    if (typeof c === 'function') return c.name || null;
    if (typeof c === 'object') {
      if (c.type) return SP.componentName(c.type);
      if (typeof c.render === 'function') return c.render.name || null;
    }
    return null;
  };

  SP.setDefault = function (exp, value) {
    var d = Object.getOwnPropertyDescriptor(exp, 'default');
    if (d && d.writable) {
      exp['default'] = value;
      return true;
    }
    if (!d || d.configurable) {
      Object.defineProperty(exp, 'default', { value: value, writable: true, enumerable: true, configurable: true });
      return true;
    }
    return false;
  };

  // Replace the default-exported component named `name` with wrap(original).
  SP.wrapComponent = function (name, wrap) {
    var done = false;
    SP.onModule(function (exp) {
      if (done) return;
      var c = SP.plainDefault(exp);
      if (!c || SP.componentName(c) !== name) return;
      done = SP.setDefault(exp, wrap(c));
      SP.log((done ? 'patched ' : 'could not patch ') + name);
    });
  };

  function wrapFactory(factory, id) {
    if (typeof factory !== 'function') return factory;
    return function () {
      var result = factory.apply(this, arguments);
      try {
        var module = arguments[4];
        var exp = module && module.exports;
        if (exp && (typeof exp === 'object' || typeof exp === 'function')) {
          for (var i = 0; i < SP.hooks.length; i++) {
            try {
              SP.hooks[i](exp, id);
            } catch (e) {
              SP.log('hook error: ' + e);
            }
          }
        }
      } catch (e) {}
      return result;
    };
  }

  var realDefine;
  Object.defineProperty(G, '__d', {
    configurable: true,
    enumerable: false,
    get: function () {
      return realDefine;
    },
    set: function (define) {
      if (typeof define !== 'function') {
        realDefine = define;
        return;
      }
      realDefine = function (factory, id) {
        var args = Array.prototype.slice.call(arguments);
        args[0] = wrapFactory(factory, id);
        return define.apply(this, args);
      };
    },
  });

  // Modules most UI patches need.
  SP.remember('react', ['createElement', 'useContext', 'createContext', 'memo', '__CLIENT_INTERNALS_DO_NOT_USE_OR_WARN_USERS_THEY_CANNOT_UPGRADE']);
  SP.remember('rn', ['View', 'Text', 'TouchableOpacity', 'AppRegistry']);
  SP.remember('redux', ['useSelector', 'useDispatch', 'Provider']);
})();
