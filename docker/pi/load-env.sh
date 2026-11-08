#!/bin/sh

load_env_file() {
  env_file=$1

  if [ ! -f "$env_file" ]; then
    return 0
  fi

  cr=$(printf '\r')

  while IFS= read -r line || [ -n "$line" ]; do
    line=${line%"$cr"}

    case "$line" in
      ""|\#*)
        continue
        ;;
    esac

    case "$line" in
      *=*)
        key=${line%%=*}
        value=${line#*=}
        ;;
      *)
        continue
        ;;
    esac

    case "$value" in
      \"*\")
        value=${value#\"}
        value=${value%\"}
        ;;
      \'*\')
        value=${value#\'}
        value=${value%\'}
        ;;
    esac

    export "$key=$value"
  done < "$env_file"
}
