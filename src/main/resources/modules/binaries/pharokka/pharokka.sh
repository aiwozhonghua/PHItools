#!/bin/bash
#init conda
conda_root=$(dirname $(which conda))
conda_root=$(dirname $conda_root)
conda_profile_path="$conda_root/etc/profile.d/conda.sh"
echo "conda profile path: $conda_profile_path"
source $conda_profile_path
#launch bakta
conda activate pharokka
echo $*
pharokka.py $*

