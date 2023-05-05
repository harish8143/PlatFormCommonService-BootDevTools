node("slave02") {
  timestamps {
    deleteDir()
    //properties ([pipelineTriggers([cron('15 11 * * *')])])
    git branch: "release/1.1", url: 'https://git-lab.epsoftinc.in/epsoft-iac/eps-jenkinslib.git'
    load("vars/appPipeline.groovy").build()
  }
}