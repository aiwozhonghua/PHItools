#!/bin/bash
#init conda
conda_root=$(dirname $(which conda))
conda_root=$(dirname $conda_root)
conda_profile_path="$conda_root/etc/profile.d/conda.sh"
source $conda_profile_path
#launch prokka
conda activate prokka
echo $*
prokka $*
