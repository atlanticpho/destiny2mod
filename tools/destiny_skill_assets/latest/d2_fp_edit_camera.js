/* Local Blockbench companion for the two explicitly exported FP projects.
 * Requires the already installed Cameras plugin. Does not alter runtime assets.
 */
(() => {
  const projectData = new WeakMap();
  const wrapped = new Map();
  const views = new Map();
  const actions = [];
  const subscriptions = [];
  let active = false;

  function data() {
    return typeof Project !== 'undefined' && Project ? projectData.get(Project) : null;
  }
  function camera() {
    return typeof CameraElement === 'undefined' ? null
      : CameraElement.all.find(e => e.name === 'MC_FP_CAMERA');
  }
  function applyProjection(preview, cam, info) {
    if (!preview || !cam || !info) return;
    if (!views.has(preview)) views.set(preview, {
      aspect_ratio: preview.aspect_ratio, near: preview.camPers.near,
      far: preview.camPers.far, fov: preview.camPers.fov,
    });
    preview.aspect_ratio = cam.aspect_ratio[0] / cam.aspect_ratio[1];
    preview.resize();
    preview.camPers.near = info.camera.near;
    preview.camPers.far = info.camera.far;
    preview.setFOV(cam.fov); // Exact MC vertical FOV; no Cameras 1.001 padding.
    preview.camPers.updateProjectionMatrix();
  }
  function restoreView() {
    for (const [p,v] of views) {
      p.aspect_ratio = v.aspect_ratio;
      p.resize();
      p.camPers.near = v.near; p.camPers.far = v.far;
      p.setFOV(v.fov); p.camPers.updateProjectionMatrix();
    }
    views.clear();
  }
  function restore(silent = false) {
    const info = data();
    if (!info) {
      if (!silent) Blockbench.showQuickMessage('请先打开导出的第一人称调整工程');
      return;
    }
    const cam = camera();
    const preview = Preview.all.find(p => p.id === 'main');
    if (!cam || !preview) {
      if (!silent) Blockbench.showQuickMessage('请启用 Cameras 插件后重新打开 BB 文件');
      return;
    }
    if (!wrapped.has(cam)) {
      const original = cam.updatePreviewCamera;
      wrapped.set(cam, original);
      cam.updatePreviewCamera = function (...args) {
        original.apply(this, args);
        if (active && data()) {
          const view = Preview.all.find(p => p.id === this.linked_preview);
          applyProjection(view, this, data());
        }
      };
    }
    cam.linked_preview = 'main';
    cam.camera_linked = true;
    cam.updatePreviewCamera();
    applyProjection(preview, cam, info);
    if (!silent) Blockbench.showQuickMessage('MC 相机已定位；FOV '+cam.fov+'°，比例 '+cam.aspect_ratio.join(':'));
  }
  function onParsed({model}) {
    if (model.d2_fp_edit && typeof Project !== 'undefined' && Project) {
      projectData.set(Project, JSON.parse(JSON.stringify(model.d2_fp_edit)));
      const owner = Project;
      setTimeout(() => {
        if (!active || Project !== owner) return;
        if (Project.animations.length === 1) {
          Modes.options.animate.select();
          Project.animations[0].select();
          Timeline.setTime(0);
          Animator.preview();
        }
        restore(true);
      }, 0);
    }
  }
  function onCompile({model}) {
    const info = data(); if (!info) return;
    const saved = JSON.parse(JSON.stringify(info));
    const cam = camera();
    if (cam) {
      saved.camera.position = [...cam.position];
      saved.camera.rotation = [...cam.rotation];
      saved.camera.vertical_fov = cam.fov;
      saved.camera.aspect = [...cam.aspect_ratio];
    }
    model.d2_fp_edit = saved;
  }
  function onSelect() {
    if (data()) setTimeout(() => { if (active) restore(true); }, 0);
    else restoreView();
  }

  Plugin.register('d2_fp_edit_camera', {
    title: 'D2 FP 编辑相机', author: 'Local project tools', version: '1.0.0',
    description: '为飞锤/加重飞刀调整工程恢复 MC 第一人称相机、比例与近裁剪。',
    variant: 'both', min_version: '5.0.0',
    onload() {
      active = true;
      Codecs.project.on('parsed', onParsed);
      Codecs.project.on('compile', onCompile);
      subscriptions.push(() => Codecs.project.removeListener('parsed', onParsed));
      subscriptions.push(() => Codecs.project.removeListener('compile', onCompile));
      Blockbench.on('select_project', onSelect);
      subscriptions.push(() => Blockbench.removeListener('select_project', onSelect));
      const action = new Action('d2_restore_fp_edit_camera', {
        name: '恢复 MC 第一人称编辑相机', icon: 'videocam', click: () => restore(),
      });
      actions.push(action); MenuBar.addAction(action, 'view');
      // When loading this companion after a file, re-open that file once so
      // its project metadata is read by the parsed hook.
      Blockbench.showQuickMessage('相机工具已加载；请打开或重新打开两个 FP 工程');
    },
    onunload() {
      active = false;
      subscriptions.forEach(f => f());
      actions.forEach(a => a.delete());
      for (const [cam, original] of wrapped) cam.updatePreviewCamera = original;
      wrapped.clear();restoreView();
    },
  });
})();
