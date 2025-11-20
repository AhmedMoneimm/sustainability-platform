import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-settings-page',
  templateUrl: './settings-page.component.html',
  styleUrls: ['./settings-page.component.scss']
})
export class SettingsPageComponent implements OnInit {
  profileForm: FormGroup;
  passwordForm: FormGroup;
  notificationSettings = {
    emailAlerts: true,
    energyThreshold: true,
    weeklyReports: false,
    systemUpdates: true
  };
  appearance = {
    theme: 'dark',
    compactMode: false,
    showAnimations: true
  };

  savingProfile = false;
  savingPassword = false;
  profileSuccess = false;
  passwordSuccess = false;

  constructor(
    private formBuilder: FormBuilder,
    private authService: AuthService
  ) {
    const currentUser = this.authService.getCurrentUser();
    
    this.profileForm = this.formBuilder.group({
      name: [currentUser?.name || '', [Validators.required, Validators.minLength(2)]],
      email: [currentUser?.email || '', [Validators.required, Validators.email]]
    });

    this.passwordForm = this.formBuilder.group({
      currentPassword: ['', [Validators.required]],
      newPassword: ['', [Validators.required, Validators.minLength(6)]],
      confirmPassword: ['', [Validators.required]]
    });
  }

  ngOnInit(): void {}

  updateProfile(): void {
    if (this.profileForm.invalid) return;

    this.savingProfile = true;
    // Simulate API call
    setTimeout(() => {
      this.savingProfile = false;
      this.profileSuccess = true;
      setTimeout(() => this.profileSuccess = false, 3000);
    }, 1000);
  }

  updatePassword(): void {
    if (this.passwordForm.invalid) return;

    if (this.passwordForm.value.newPassword !== this.passwordForm.value.confirmPassword) {
      alert('Passwords do not match!');
      return;
    }

    this.savingPassword = true;
    // Simulate API call
    setTimeout(() => {
      this.savingPassword = false;
      this.passwordSuccess = true;
      this.passwordForm.reset();
      setTimeout(() => this.passwordSuccess = false, 3000);
    }, 1000);
  }

  saveNotifications(): void {
    // Save notification settings
    localStorage.setItem('notificationSettings', JSON.stringify(this.notificationSettings));
    alert('Notification preferences saved!');
  }

  saveAppearance(): void {
    // Save appearance settings
    localStorage.setItem('appearanceSettings', JSON.stringify(this.appearance));
    alert('Appearance preferences saved!');
  }

  exportData(): void {
    const data = {
      profile: this.profileForm.value,
      notifications: this.notificationSettings,
      appearance: this.appearance,
      exportDate: new Date().toISOString()
    };

    const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `settings-export-${new Date().toISOString().split('T')[0]}.json`;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    window.URL.revokeObjectURL(url);
  }

  clearCache(): void {
    if (confirm('This will clear all cached data. Continue?')) {
      localStorage.clear();
      alert('Cache cleared successfully!');
    }
  }
}

