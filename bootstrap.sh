#!/bin/bash

HOOKS_RELATIVE_PATH="docs/hooks"
GIT_HOOKS_RELATIVE_PATH=".git/hooks"

function realpath {
	[[ $1 = /* ]] && echo "$1" || echo "$PWD/${1#./}"
}

function link_hook() {
    working_path=$1
    hook_name=$2

    cd ${working_path}/${GIT_HOOKS_RELATIVE_PATH}
    rm -f "${hook_name}"

    ln -s ../../${HOOKS_RELATIVE_PATH}/${hook_name} ${hook_name}

    cd - > /dev/null
}

WORKING_PATH=$( dirname $( realpath "$0" ) )

#
# Main
#

echo -n "Configuring git hooks... "
link_hook "${WORKING_PATH}" "pre-push"
echo "done"
