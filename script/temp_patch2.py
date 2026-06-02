import codecs, os

path = r'd:\zhangyt\zhangyt\code\fabaosi\ruoyi-vue-pro\qinlan-module-fabaosi\src\main\java\com\qinlan\module\fabaosi\service\formsubmission\FormSubmissionServiceImpl.java'
print('Path exists:', os.path.exists(path))

with open(path, 'r', encoding='utf-8') as f:
    content = f.read()

print('File length:', len(content))
print('Last 100 chars:', repr(content[-100:]))

# Try to find the last occurrence of "}\n}"
idx = content.rfind('    }\n}')
if idx >= 0:
    print('Found at', idx)
    new_content = content[:idx + 8] + '\n\n    @Override\n    @Transactional(rollbackFor = Exception.class)\n    public void completeSubmission(Long id, String remark) {\n        FormSubmissionDO submission = submissionMapper.selectById(id);\n        if (submission == null) {\n            throw exception(FORM_SUBMISSION_NOT_EXISTS);\n        }\n        submission.setStatus(SubmissionStatusEnum.COMPLETED);\n        submission.setRemark(remark);\n        submissionMapper.updateById(submission);\n        log.info("completeSubmission: id={}, remark={}", id, remark);\n    }\n' + content[idx + 8:]
    with open(path, 'w', encoding='utf-8') as f:
        f.write(new_content)
    print('Done!')
else:
    print('NOT FOUND')
    # Try alternative patterns
    if content.endswith('    }\n}\n'):
        print('File ends with: }\\n}\\n')
    if content.endswith('    }\r\n}\r\n'):
        print('File ends with: }\\r\\n}\\r\\n')
    # Show last 3 lines
    lines = content.split('\n')
    for i, line in enumerate(lines[-5:]):
        print(f'Line {len(lines)-5+i}: {repr(line)}')
