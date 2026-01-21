setopt errexit nounset pipefail

brew install openjdk@17

java -version
echo "JAVA_HOME=$JAVA_HOME"

printenv