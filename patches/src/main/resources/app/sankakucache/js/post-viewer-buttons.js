// Post viewer: smaller vote stars, plus Download and Add to collection buttons next to them.
//
// The bar under a post is HeaderLeftContainer (stars + vote count) and HeaderRightContainer
// (heart, comments, arrow). HeaderLeftContainer is wrapped so its row gets two extra buttons after
// the vote count, and RatingComponent gets a smaller star size only inside that row.
(function () {
  var SP = globalThis.__sankakuPatches;
  if (!SP) return;

  var STAR_SIZE = __STAR_SIZE__;
  var SHOW_DOWNLOAD = __SHOW_DOWNLOAD__;
  var SHOW_COLLECTION = __SHOW_COLLECTION__;

  SP.remember('postActions', ['downloadPostAction', 'votePostAction']);
  SP.remember('postSelectors', ['selectCurrentPost', 'selectFilterIndex']);
  SP.remember('navigation', ['navigateWithParams']);
  SP.remember('notifications', ['showLoginInAppNotification']);
  SP.remember('scenes', ['ScenesKey']);
  SP.remember('icon', ['VectorIconType']);

  var smallStarsContext = null;
  function smallStars(React) {
    if (!smallStarsContext) smallStarsContext = React.createContext(false);
    return smallStarsContext;
  }

  // Stars use [styles.star (33x33), customStyle]; pass a smaller size inside the post viewer only.
  SP.wrapComponent('RatingComponent', function (Original) {
    function PatchedRatingComponent(props) {
      var React = SP.mods.react;
      if (!React) return null;
      var small = React.useContext(smallStars(React));
      if (small && props && props.customStyle == null) {
        var next = {};
        for (var k in props) next[k] = props[k];
        next.customStyle = { width: STAR_SIZE, height: STAR_SIZE };
        props = next;
      }
      return React.createElement(Original, props);
    }
    return PatchedRatingComponent;
  });

  function currentPost(state) {
    var sel = SP.mods.postSelectors;
    return sel.selectCurrentPost(state, sel.selectFilterIndex(state));
  }

  function requireLogin(post) {
    var scenes = SP.mods.scenes && SP.mods.scenes.ScenesKey;
    SP.mods.notifications.showLoginInAppNotification({
      key: scenes ? scenes.DETAIL_POST : 'DetailPost',
      postId: post && post.id,
    });
  }

  function iconButton(React, RN, name, onPress) {
    var iconMod = SP.mods.icon;
    var child;
    if (iconMod && iconMod['default']) {
      child = React.createElement(iconMod['default'], {
        type: iconMod.VectorIconType.MaterialIconsIcon,
        name: name,
        size: 26,
        color: '#FFFFFF',
      });
    } else {
      child = React.createElement(RN.Text, { style: { color: '#FFFFFF', fontSize: 20 } }, name === 'file-download' ? '\u2B07' : '+');
    }
    return React.createElement(
      RN.TouchableOpacity,
      {
        key: name,
        onPress: onPress,
        hitSlop: { top: 10, bottom: 10, left: 8, right: 8 },
        style: { marginLeft: 14, justifyContent: 'center', alignItems: 'center' },
      },
      child,
    );
  }

  SP.wrapComponent('HeaderLeftContainer', function (Original) {
    function PatchedHeaderLeftContainer(props) {
      var React = SP.mods.react;
      var RN = SP.mods.rn;
      var redux = SP.mods.redux;
      if (!React || !RN || !redux || !SP.mods.postSelectors || typeof Original !== 'function') {
        return React ? React.createElement(Original, props) : null;
      }

      var post = redux.useSelector(currentPost);
      var dispatch = redux.useDispatch();
      var loggedIn = !!(props && props.token && props.token.length);
      // Reading a book shows the book's rating here, not a single post's.
      var showButtons = !(props && props.isReadingBook) && post != null;

      var buttons = [];

      if (showButtons && SHOW_DOWNLOAD && SP.mods.postActions) {
        buttons.push(
          iconButton(React, RN, 'file-download', function () {
            if (!loggedIn) return requireLogin(post);
            dispatch(SP.mods.postActions.downloadPostAction());
          }),
        );
      }

      if (showButtons && SHOW_COLLECTION && SP.mods.navigation && SP.mods.scenes) {
        buttons.push(
          iconButton(React, RN, 'library-add', function () {
            if (!loggedIn) return requireLogin(post);
            SP.mods.navigation.navigateWithParams(SP.mods.scenes.ScenesKey.ADD_TO_COLLECTION_TAB, { postId: post.id });
          }),
        );
      }

      // Render the original row (style leftHeader: row, flex 1) and put the buttons inside it,
      // after the vote count. A separate wrapper row would collapse leftHeader to zero width.
      // Original is a plain function component, so calling it here runs its hooks as part of
      // this component, in the same order on every render.
      var row = Original(props);
      if (!row || !row.props) return row;
      var kids = row.props.children;
      kids = Array.isArray(kids) ? kids.slice() : [kids];
      if (kids.length) {
        kids[0] = React.createElement(smallStars(React).Provider, { value: true }, kids[0]);
      }
      return React.cloneElement.apply(React, [row, null].concat(kids, buttons));
    }

    // Keep the original's memo behaviour (it re-renders when its props change).
    var React = SP.mods.react;
    return React && React.memo ? React.memo(PatchedHeaderLeftContainer) : PatchedHeaderLeftContainer;
  });
})();
