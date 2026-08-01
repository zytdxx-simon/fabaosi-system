import codecs

path = r'd:\zhangyt\zhangyt\code\fabaosi\ruoyi-vue-pro\qinlan-module-fabaosi\src\main\java\com\qinlan\module\fabaosi\service\formsubmission\FormSubmissionServiceImpl.java'

with open(path, 'r', encoding='utf-8') as f:
    content = f.read()

old = '    }\n}'
new = '''    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeSubmission(Long id, String remark) {
        FormSubmissionDO submission = submissionMapper.selectById(id);
        if (submission == null) {
            throw exception(FORM_SUBMISSION_NOT_EXISTS);
        }
        submission.setStatus(SubmissionStatusEnum.COMPLETED);
        submission.setRemark(remark);
        submissionMapper.updateById(submission);
        log.info("completeSubmission: id={}, remark={}", id, remark);
    }
}'''

content = content.replace(old, new, 1)

with open(path, 'w', encoding='utf-8') as f:
    f.write(content)

print('Done')
