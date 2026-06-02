$path = "d:\zhangyt\zhangyt\code\fabaosi\ruoyi-vue-pro\qinlan-module-fabaosi\src\main\java\com\qinlan\module\fabaosi\service\formsubmission\FormSubmissionServiceImpl.java"
$lines = [System.IO.File]::ReadAllLines($path, [System.Text.Encoding]::UTF8)
$newLines = New-Object System.Collections.ArrayList
$added = $false

for ($i = 0; $i -lt $lines.Count; $i++) {
    $line = $lines[$i]
    if (!$added -and $line.Trim() -eq '}' -and $i -eq $lines.Count - 1) {
        [void]$newLines.Add('')
        [void]$newLines.Add('    @Override')
        [void]$newLines.Add('    @Transactional(rollbackFor = Exception.class)')
        [void]$newLines.Add('    public void completeSubmission(Long id, String remark) {')
        [void]$newLines.Add('        FormSubmissionDO submission = submissionMapper.selectById(id);')
        [void]$newLines.Add('        if (submission == null) {')
        [void]$newLines.Add('            throw exception(FORM_SUBMISSION_NOT_EXISTS);')
        [void]$newLines.Add('        }')
        [void]$newLines.Add('        submission.setStatus(SubmissionStatusEnum.COMPLETED);')
        [void]$newLines.Add('        submission.setRemark(remark);')
        [void]$newLines.Add('        submissionMapper.updateById(submission);')
        [void]$newLines.Add('        log.info("completeSubmission: id={}, remark={}", id, remark);')
        [void]$newLines.Add('    }')
        $added = $true
    }
    [void]$newLines.Add($line)
}

[System.IO.File]::WriteAllLines($path, [string[]]$newLines.ToArray(), [System.Text.Encoding]::UTF8)
Write-Host "Done"
