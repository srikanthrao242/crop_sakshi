timestamp=${date + "%Y-%m-%d-%H-%M-%S"}

sbt dist

docker build -t