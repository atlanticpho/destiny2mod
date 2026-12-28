'use strict';
const path=require('node:path');
const {execFileSync}=require('node:child_process');
exports.prepare=(asarPath,bootstrap)=>{
  const python=process.env.D2_PYTHON || 'C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe';
  const executable=execFileSync(python,[path.join(__dirname,'shared_blockbench.py'),asarPath],{encoding:'utf8',windowsHide:true}).trim();
  process.env.D2_BB_QA_BOOTSTRAP=path.resolve(bootstrap);
  return executable;
};
